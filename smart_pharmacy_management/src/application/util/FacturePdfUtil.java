package application.util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;

import javax.imageio.ImageIO;

/**
 * Exporte une facture en PDF sans aucune dependance externe.
 *
 * <p>Le PDF est genere a la main (format standard), police de base
 * Helvetica / Helvetica-Bold / Times-Italic, encodage WinAnsi (gestion
 * des accents francais). Structure : catalogue, pages, page A4, polices
 * et un unique flux de contenu, table d'xref correcte et trailer valide.</p>
 */
public final class FacturePdfUtil {

    private static final Charset CP1252 =
            Charset.forName("windows-1252");

    private static final CharsetEncoder ENCODEUR_CP1252 =
            CP1252.newEncoder();

    private static final double[] VERT_FONCE = {0.024, 0.306, 0.231};
    private static final double[] VERT = {0.016, 0.471, 0.341};
    private static final double[] VERT_CLAIR = {0.941, 0.992, 0.957};
    private static final double[] VERT_PALE = {0.820, 0.980, 0.898};
    private static final double[] GRIS_CLAIR = {0.973, 0.980, 0.988};
    private static final double[] GRIS = {0.580, 0.639, 0.722};
    private static final double[] TEXTE = {0.122, 0.161, 0.216};
    private static final double[] OR = {0.831, 0.686, 0.216};
    private static final double[] BLANC = {1, 1, 1};

    private static final String CHEMIN_LOGO = "/pictures/logo.png";
    private static final int TAILLE_LOGO = 128;

    private FacturePdfUtil() {
    }

    private static final class LogoPdf {

        private final byte[] rgb;
        private final byte[] alpha;
        private final int largeur;
        private final int hauteur;

        private LogoPdf(byte[] rgb, byte[] alpha, int largeur, int hauteur) {
            this.rgb = rgb;
            this.alpha = alpha;
            this.largeur = largeur;
            this.hauteur = hauteur;
        }
    }

    /**
     * Une ligne de la facture (valeurs deja formatees pour l'affichage).
     */
    public static final class Ligne {

        private final String medicament;
        private final String quantite;
        private final String prixUnitaire;
        private final String total;

        public Ligne(
                String medicament,
                String quantite,
                String prixUnitaire,
                String total
        ) {
            this.medicament = medicament;
            this.quantite = quantite;
            this.prixUnitaire = prixUnitaire;
            this.total = total;
        }
    }

    /**
     * Ecrit le PDF de la facture dans le fichier indique.
     *
     * @throws IOException si le fichier ne peut pas etre ecrit
     */
    public static void exporter(
            File fichier,
            String nomPharmacie,
            String adresse,
            String telephone,
            String numeroFacture,
            String numeroVente,
            String dateFacture,
            String client,
            String pharmacien,
            String montantTotal,
            List<Ligne> lignes
    ) throws IOException {

        exporter(fichier, nomPharmacie, adresse, telephone,
                numeroFacture, numeroVente, dateFacture, client, pharmacien,
                montantTotal, lignes, "PAYÉE", "Vente",
                "Facture acquittée. Conservez ce document",
                "pour tout échange ou réclamation.");
    }

    public static void exporter(
            File fichier,
            String nomPharmacie,
            String adresse,
            String telephone,
            String numeroFacture,
            String reference,
            String dateFacture,
            String client,
            String pharmacien,
            String montantTotal,
            List<Ligne> lignes,
            String statutPaiement,
            String libelleReference,
            String noteLigne1,
            String noteLigne2
    ) throws IOException {

        if (statutPaiement == null || statutPaiement.isBlank()) statutPaiement = "PAYÉE";
        if (libelleReference == null || libelleReference.isBlank()) libelleReference = "Vente";
        if (noteLigne1 == null) noteLigne1 = "";
        if (noteLigne2 == null) noteLigne2 = "";

        LogoPdf logo = preparerLogo();
        StringBuilder contenu = new StringBuilder();

        // -------------------------------------------------
        // FILIGRANE : LOGO DE L'APPLICATION EN ARRIERE-PLAN
        // -------------------------------------------------

        if (logo != null) {
            contenu.append("q\n")
                    .append("/GSLogo gs\n")
                    .append("176 0 0 176 210 320 cm\n")
                    .append("/Logo Do\n")
                    .append("Q\n");
        }

        // -------------------------------------------------
        // EN-TETE COLORE : LOGO DE L'APPLICATION + PHARMACIE + REFERENCES
        // -------------------------------------------------

        contenu.append(rectangleRempli(0, 742, 595, 100, VERT_FONCE));
        contenu.append(rectangleRempli(0, 742, 595, 2.5, OR));

        if (logo != null) {
            contenu.append(rectangleArrondiRempli(38, 760, 70, 70, 14, BLANC));
            contenu.append(rectangleArrondiContour(38, 760, 70, 70, 14, OR, 1.4));
            contenu.append("q\n")
                    .append("58 0 0 58 44 766 cm\n")
                    .append("/Logo Do\n")
                    .append("Q\n");
        }

        contenu.append(couleur(BLANC));
        contenu.append(texte("F2", 17, 122, 804,
                tronquer(nomPharmacie, 45)));
        contenu.append(texte("F1", 9, 122, 788,
                tronquer(adresse, 55)));
        contenu.append(texte("F1", 9, 122, 774,
                tronquer(telephone, 55)));

        contenu.append(texte("F2", 18, 410, 810, "FACTURE"));
        double largeurStatut = Math.max(38, statutPaiement.length() * 4.8 + 12);
        double xStatut = 530 - largeurStatut;
        contenu.append(rectangleRempli(xStatut, 792, largeurStatut, 14, VERT_CLAIR));
        contenu.append(couleur(VERT_FONCE));
        contenu.append(texte("F2", 7, xStatut + 5, 796, statutPaiement));
        contenu.append(couleur(BLANC));
        contenu.append(texte("F1", 8.5, 410, 776,
                "N\u00b0 facture : " + tronquer(numeroFacture, 18)));
        contenu.append(texte("F1", 8.5, 410, 764,
                libelleReference + " : " + tronquer(reference, 18)));
        contenu.append(texte("F1", 8.5, 410, 752,
                "Date        : " + tronquer(dateFacture, 22)));

        // -------------------------------------------------
        // CARTES CLIENT / PHARMACIEN / FACTURE
        // -------------------------------------------------

        contenu.append(rectangleRempli(45, 690, 160, 48, VERT_CLAIR));
        contenu.append(rectangleRempli(217, 690, 160, 48, VERT_CLAIR));
        contenu.append(rectangleRempli(389, 690, 160, 48, VERT_CLAIR));
        contenu.append(rectangleRempli(45, 690, 4, 48, VERT));
        contenu.append(rectangleRempli(217, 690, 4, 48, VERT));
        contenu.append(rectangleRempli(389, 690, 4, 48, VERT));

        contenu.append(couleur(VERT));
        contenu.append(texte("F2", 7, 59, 722, "FACTUR\u00c9 \u00c0"));
        contenu.append(texte("F2", 7, 231, 722, "PHARMACIEN"));
        contenu.append(texte("F2", 7, 403, 722, "N\u00b0 DE FACTURE"));

        contenu.append(couleur(TEXTE));
        contenu.append(texte("F2", 10, 59, 704,
                tronquer(client, 28)));
        contenu.append(texte("F2", 10, 231, 704,
                tronquer(pharmacien, 28)));
        contenu.append(texte("F2", 10, 403, 704,
                tronquer(numeroFacture, 28)));

        // -------------------------------------------------
        // TABLEAU
        // -------------------------------------------------

        double enteteTableau = 646;
        contenu.append(rectangleRempli(45, enteteTableau, 505, 22, VERT));
        contenu.append(couleur(BLANC));
        contenu.append(texte("F2", 8.5, 57, enteteTableau + 7,
                "D\u00c9SIGNATION"));
        contenu.append(texte("F2", 8.5, 358, enteteTableau + 7, "QT\u00c9"));
        contenu.append(texte("F2", 8.5, 410, enteteTableau + 7, "PRIX UNITAIRE"));
        contenu.append(texte("F2", 8.5, 500, enteteTableau + 7, "TOTAL"));

        double y = 632;
        int affichees = 0;
        int maxLignes = 23;

        if (lignes != null) {
            for (Ligne ligne : lignes) {
                if (affichees >= maxLignes) {
                    break;
                }
                if (affichees % 2 == 1) {
                    contenu.append(rectangleRempli(45, y - 5, 505, 17, GRIS_CLAIR));
                }
                contenu.append(ligneHorizontale(45, y - 6, 550, y - 6, GRIS_CLAIR, 0.6));
                contenu.append(couleur(TEXTE));
                contenu.append(texte("F1", 8.5, 57, y,
                        tronquer(ligne.medicament, 46)));
                contenu.append(texte("F1", 8.5, 358, y, ligne.quantite));
                contenu.append(texte("F1", 8.5, 410, y, ligne.prixUnitaire));
                contenu.append(texte("F1", 8.5, 500, y, ligne.total));
                y -= 17;
                affichees++;
            }

            if (lignes.size() > affichees) {
                contenu.append(couleur(GRIS));
                contenu.append(texte("F1", 8, 57, y,
                        "(+" + (lignes.size() - affichees)
                                + " ligne(s) non affich\u00e9e(s)...)"));
                y -= 15;
            }
        }

        // -------------------------------------------------
        // TOTAL
        // -------------------------------------------------

        double totalY = 178;
        contenu.append(rectangleRempli(330, totalY, 220, 44, VERT_PALE));
        contenu.append(rectangleContour(330, totalY, 220, 44, VERT, 0.8));
        contenu.append(couleur(VERT));
        contenu.append(texte("F2", 7.5, 345, totalY + 28,
                "MONTANT TOTAL \u00c0 PAYER"));
        contenu.append(texte("F2", 15, 430, totalY + 10,
                tronquer(montantTotal, 18)));

        // -------------------------------------------------
        // REMERCIEMENTS, SIGNATURE ET CACHET
        // -------------------------------------------------

        contenu.append(ligneHorizontale(45, 158, 550, 158, GRIS_CLAIR, 0.8));
        contenu.append(couleur(VERT));
        contenu.append(texte("F2", 11, 45, 138,
                "Merci de votre confiance"));
        contenu.append(couleur(GRIS));
        contenu.append(texte("F1", 7.5, 45, 124, noteLigne1));
        contenu.append(texte("F1", 7.5, 45, 113, noteLigne2));

        contenu.append(couleur(TEXTE));
        contenu.append(texte("F3", 15, 315, 112,
                tronquer(pharmacien, 28)));
        contenu.append(ligneHorizontale(315, 104, 445, 104, GRIS, 0.8));
        contenu.append(couleur(GRIS));
        contenu.append(texte("F1", 7, 315, 92,
                "Signature du pharmacien"));

        double cachetX = 490;
        double cachetY = 102;
        contenu.append(couleur(VERT));
        contenu.append(cercleContour(cachetX, cachetY, 40, VERT, 2.2));
        contenu.append(cercleContour(cachetX, cachetY, 33, VERT, 0.8));
        contenu.append(texteCentre("F2", 7, cachetX, cachetY + 18,
                "PHARMACIE"));
        contenu.append(texteCentre("F2", 6.5, cachetX, cachetY + 7,
                nomCachet(nomPharmacie)));
        contenu.append(couleur(VERT));
        contenu.append(texteCentre("F1", 5.8, cachetX, cachetY - 6,
                "CACHET OFFICIEL"));
        contenu.append(texteCentre("F1", 6.5, cachetX, cachetY - 17,
                premiers(dateFacture, 10)));

        // -------------------------------------------------
        // PIED DE PAGE
        // -------------------------------------------------

        contenu.append(couleur(GRIS));
        contenu.append(texte("F1", 7, 45, 28,
                "Document g\u00e9n\u00e9r\u00e9 par "
                        + tronquer(nomPharmacie, 45)
                        + " \u2013 facture "
                        + tronquer(numeroFacture, 20)));

        // -------------------------------------------------
        // ASSEMBLAGE DU DOCUMENT
        // -------------------------------------------------

        String contenuFinal = contenu.toString();
        byte[] contenuBytes = contenuFinal.getBytes(CP1252);

        StringBuilder doc = new StringBuilder();

        int nombreObjets = logo == null ? 8 : 11;
        int[] offsets = new int[nombreObjets];
        String ressourcesLogo = logo == null
                ? ""
                : " /XObject << /Logo 8 0 R >> /ExtGState << /GSLogo 10 0 R >>";

        doc.append("%PDF-1.4\n");
        doc.append("%\u00e2\u00e3\u00cf\u00d3\n");

        offsets[1] = doc.length();
        doc.append("1 0 obj\n")
                .append("<< /Type /Catalog /Pages 2 0 R >>\n")
                .append("endobj\n");

        offsets[2] = doc.length();
        doc.append("2 0 obj\n")
                .append("<< /Type /Pages /Kids [3 0 R] /Count 1 >>\n")
                .append("endobj\n");

        offsets[3] = doc.length();
        doc.append("3 0 obj\n")
                .append("<< /Type /Page /Parent 2 0 R\n")
                .append("   /MediaBox [0 0 595 842]\n")
                .append("   /Resources << /Font "
                        + "<< /F1 4 0 R /F2 5 0 R /F3 7 0 R >>")
                .append(ressourcesLogo)
                .append(" >>\n")
                .append("   /Contents 6 0 R >>\n")
                .append("endobj\n");

        offsets[4] = doc.length();
        doc.append("4 0 obj\n")
                .append("<< /Type /Font /Subtype /Type1 "
                        + "/BaseFont /Helvetica "
                        + "/Encoding /WinAnsiEncoding >>\n")
                .append("endobj\n");

        offsets[5] = doc.length();
        doc.append("5 0 obj\n")
                .append("<< /Type /Font /Subtype /Type1 "
                        + "/BaseFont /Helvetica-Bold "
                        + "/Encoding /WinAnsiEncoding >>\n")
                .append("endobj\n");

        offsets[6] = doc.length();
        doc.append("6 0 obj\n")
                .append("<< /Length ")
                .append(contenuBytes.length)
                .append(" >>\n")
                .append("stream\n");
        doc.append(contenuFinal);
        doc.append("\nendstream\n")
                .append("endobj\n");

        offsets[7] = doc.length();
        doc.append("7 0 obj\n")
                .append("<< /Type /Font /Subtype /Type1 "
                        + "/BaseFont /Times-Italic "
                        + "/Encoding /WinAnsiEncoding >>\n")
                .append("endobj\n");

        if (logo != null) {
            String rgbHex = fluxHex(logo.rgb);
            offsets[8] = doc.length();
            doc.append("8 0 obj\n")
                    .append("<< /Type /XObject /Subtype /Image /Width ")
                    .append(logo.largeur)
                    .append(" /Height ")
                    .append(logo.hauteur)
                    .append(" /ColorSpace /DeviceRGB /BitsPerComponent 8")
                    .append(" /Filter [/ASCIIHexDecode /FlateDecode]")
                    .append(" /SMask 9 0 R /Interpolate true /Length ")
                    .append(rgbHex.length())
                    .append(" >>\n")
                    .append("stream\n")
                    .append(rgbHex)
                    .append("\nendstream\nendobj\n");

            String alphaHex = fluxHex(logo.alpha);
            offsets[9] = doc.length();
            doc.append("9 0 obj\n")
                    .append("<< /Type /XObject /Subtype /Image /Width ")
                    .append(logo.largeur)
                    .append(" /Height ")
                    .append(logo.hauteur)
                    .append(" /ColorSpace /DeviceGray /BitsPerComponent 8")
                    .append(" /Filter [/ASCIIHexDecode /FlateDecode]")
                    .append(" /Length ")
                    .append(alphaHex.length())
                    .append(" >>\n")
                    .append("stream\n")
                    .append(alphaHex)
                    .append("\nendstream\nendobj\n");

            offsets[10] = doc.length();
            doc.append("10 0 obj\n")
                    .append("<< /Type /ExtGState /ca 0.045 /CA 0.045 >>\n")
                    .append("endobj\n");
        }

        int xrefOffset = doc.length();

        doc.append("xref\n")
                .append("0 ")
                .append(nombreObjets)
                .append("\n")
                .append("0000000000 65535 f \n");

        for (int i = 1; i < nombreObjets; i++) {
            doc.append(String.format("%010d 00000 n \n",
                    offsets[i]));
        }

        doc.append("trailer\n")
                .append("<< /Size ")
                .append(nombreObjets)
                .append(" /Root 1 0 R >>\n")
                .append("startxref\n")
                .append(xrefOffset)
                .append("\n")
                .append("%%EOF\n");

        Files.write(
                fichier.toPath(),
                doc.toString().getBytes(CP1252)
        );
    }

    // =========================================================
    // LOGO DE L'APPLICATION
    // =========================================================

    private static LogoPdf preparerLogo() {
        try (InputStream entree = FacturePdfUtil.class.getResourceAsStream(CHEMIN_LOGO)) {
            if (entree == null) return null;

            BufferedImage source = ImageIO.read(entree);
            if (source == null) return null;

            BufferedImage image = new BufferedImage(TAILLE_LOGO, TAILLE_LOGO,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphique = image.createGraphics();
            graphique.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphique.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            graphique.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphique.drawImage(source, 0, 0, TAILLE_LOGO, TAILLE_LOGO, null);
            graphique.dispose();

            int[] pixels = image.getRGB(0, 0, TAILLE_LOGO, TAILLE_LOGO,
                    null, 0, TAILLE_LOGO);
            byte[] rgb = new byte[TAILLE_LOGO * TAILLE_LOGO * 3];
            byte[] alpha = new byte[TAILLE_LOGO * TAILLE_LOGO];

            for (int i = 0; i < pixels.length; i++) {
                int pixel = pixels[i];
                alpha[i] = (byte) ((pixel >>> 24) & 0xFF);
                rgb[i * 3] = (byte) ((pixel >>> 16) & 0xFF);
                rgb[i * 3 + 1] = (byte) ((pixel >>> 8) & 0xFF);
                rgb[i * 3 + 2] = (byte) (pixel & 0xFF);
            }

            return new LogoPdf(rgb, alpha, TAILLE_LOGO, TAILLE_LOGO);
        } catch (IOException e) {
            return null;
        }
    }

    private static String fluxHex(byte[] donnees) {
        byte[] compresse = compresser(donnees);
        char[] hex = "0123456789ABCDEF".toCharArray();
        StringBuilder sb = new StringBuilder(compresse.length * 2 + 1);

        for (byte octet : compresse) {
            int valeur = octet & 0xFF;
            sb.append(hex[valeur >>> 4]).append(hex[valeur & 0x0F]);
        }

        return sb.append('>').toString();
    }

    private static byte[] compresser(byte[] donnees) {
        Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        try {
            deflater.setInput(donnees);
            deflater.finish();

            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            byte[] tampon = new byte[4096];

            while (!deflater.finished()) {
                int ecrits = deflater.deflate(tampon);
                sortie.write(tampon, 0, ecrits);
            }

            return sortie.toByteArray();
        } finally {
            deflater.end();
        }
    }

    // =========================================================
    // AIDES A LA COMPOSITION DU FLUX DE CONTENU
    // =========================================================

    private static String texte(
            String police,
            double taille,
            double x,
            double y,
            String valeur
    ) {

        StringBuilder sb = new StringBuilder();

        sb.append("BT /")
                .append(police)
                .append(' ')
                .append(nombre(taille))
                .append(" Tf ")
                .append(nombre(x))
                .append(' ')
                .append(nombre(y))
                .append(" Td (")
                .append(echapper(valeur))
                .append(") Tj ET\n");

        return sb.toString();
    }

    private static String texteCentre(
            String police,
            double taille,
            double centreX,
            double y,
            String valeur
    ) {

        String texte = tronquer(valeur, 40);
        double largeur = texte.length() * taille * 0.52;

        return texte(police, taille, centreX - largeur / 2, y, texte);
    }

    private static String ligneHorizontale(
            double x1,
            double y1,
            double x2,
            double y2,
            double[] couleur,
            double epaisseur
    ) {

        return couleurTrait(couleur)
                + " " + nombre(epaisseur) + " w\n"
                + nombre(x1) + " " + nombre(y1) + " m "
                + nombre(x2) + " " + nombre(y2) + " l S\n";
    }

    private static String rectangleRempli(
            double x,
            double y,
            double largeur,
            double hauteur,
            double[] couleur
    ) {

        return couleur(couleur)
                + " " + nombre(x) + " " + nombre(y)
                + " " + nombre(largeur) + " " + nombre(hauteur)
                + " re f\n";
    }

    private static String rectangleContour(
            double x,
            double y,
            double largeur,
            double hauteur,
            double[] couleur,
            double epaisseur
    ) {

        return couleurTrait(couleur)
                + " " + nombre(epaisseur) + " w\n"
                + nombre(x) + " " + nombre(y)
                + " " + nombre(largeur) + " " + nombre(hauteur)
                + " re S\n";
    }

    private static String rectangleArrondiRempli(
            double x,
            double y,
            double largeur,
            double hauteur,
            double rayon,
            double[] couleur
    ) {

        return couleur(couleur)
                + cheminRectangleArrondi(x, y, largeur, hauteur, rayon)
                + "f\n";
    }

    private static String rectangleArrondiContour(
            double x,
            double y,
            double largeur,
            double hauteur,
            double rayon,
            double[] couleur,
            double epaisseur
    ) {

        return couleurTrait(couleur)
                + " " + nombre(epaisseur) + " w\n"
                + cheminRectangleArrondi(x, y, largeur, hauteur, rayon)
                + "S\n";
    }

    private static String cheminRectangleArrondi(
            double x,
            double y,
            double largeur,
            double hauteur,
            double rayon
    ) {

        double r = Math.min(rayon, Math.min(largeur, hauteur) / 2);
        double k = 0.5522847498 * r;
        double droite = x + largeur;
        double haut = y + hauteur;

        StringBuilder sb = new StringBuilder();

        sb.append(nombre(x + r)).append(' ').append(nombre(y)).append(" m\n");
        sb.append(nombre(droite - r)).append(' ').append(nombre(y)).append(" l\n");
        sb.append(nombre(droite - r + k)).append(' ').append(nombre(y)).append(' ')
                .append(nombre(droite)).append(' ').append(nombre(y + r - k)).append(' ')
                .append(nombre(droite)).append(' ').append(nombre(y + r)).append(" c\n");
        sb.append(nombre(droite)).append(' ').append(nombre(haut - r)).append(" l\n");
        sb.append(nombre(droite)).append(' ').append(nombre(haut - r + k)).append(' ')
                .append(nombre(droite - r + k)).append(' ').append(nombre(haut)).append(' ')
                .append(nombre(droite - r)).append(' ').append(nombre(haut)).append(" c\n");
        sb.append(nombre(x + r)).append(' ').append(nombre(haut)).append(" l\n");
        sb.append(nombre(x + r - k)).append(' ').append(nombre(haut)).append(' ')
                .append(nombre(x)).append(' ').append(nombre(haut - r + k)).append(' ')
                .append(nombre(x)).append(' ').append(nombre(haut - r)).append(" c\n");
        sb.append(nombre(x)).append(' ').append(nombre(y + r)).append(" l\n");
        sb.append(nombre(x)).append(' ').append(nombre(y + r - k)).append(' ')
                .append(nombre(x + r - k)).append(' ').append(nombre(y)).append(' ')
                .append(nombre(x + r)).append(' ').append(nombre(y)).append(" c\n");
        sb.append("h\n");

        return sb.toString();
    }

    private static String cercleContour(
            double centreX,
            double centreY,
            double rayon,
            double[] couleur,
            double epaisseur
    ) {

        return couleurTrait(couleur)
                + " " + nombre(epaisseur) + " w\n"
                + cheminCercle(centreX, centreY, rayon) + "h S\n";
    }

    private static String cheminCercle(
            double centreX,
            double centreY,
            double rayon
    ) {

        double k = 0.5522847498 * rayon;

        StringBuilder sb = new StringBuilder();

        sb.append(nombre(centreX + rayon)).append(' ')
                .append(nombre(centreY)).append(" m\n");
        sb.append(nombre(centreX + rayon)).append(' ')
                .append(nombre(centreY + k)).append(' ')
                .append(nombre(centreX + k)).append(' ')
                .append(nombre(centreY + rayon)).append(' ')
                .append(nombre(centreX)).append(' ')
                .append(nombre(centreY + rayon)).append(" c\n");
        sb.append(nombre(centreX - k)).append(' ')
                .append(nombre(centreY + rayon)).append(' ')
                .append(nombre(centreX - rayon)).append(' ')
                .append(nombre(centreY + k)).append(' ')
                .append(nombre(centreX - rayon)).append(' ')
                .append(nombre(centreY)).append(" c\n");
        sb.append(nombre(centreX - rayon)).append(' ')
                .append(nombre(centreY - k)).append(' ')
                .append(nombre(centreX - k)).append(' ')
                .append(nombre(centreY - rayon)).append(' ')
                .append(nombre(centreX)).append(' ')
                .append(nombre(centreY - rayon)).append(" c\n");
        sb.append(nombre(centreX + k)).append(' ')
                .append(nombre(centreY - rayon)).append(' ')
                .append(nombre(centreX + rayon)).append(' ')
                .append(nombre(centreY - k)).append(' ')
                .append(nombre(centreX + rayon)).append(' ')
                .append(nombre(centreY)).append(" c\n");

        return sb.toString();
    }

    // =========================================================
    // AIDES FORMAT / TEXTE
    // =========================================================

    private static String couleur(double[] couleur) {

        return String.format(Locale.ROOT, "%.3f %.3f %.3f rg\n",
                couleur[0], couleur[1], couleur[2]);
    }

    private static String couleurTrait(double[] couleur) {

        return String.format(Locale.ROOT, "%.3f %.3f %.3f RG\n",
                couleur[0], couleur[1], couleur[2]);
    }

    private static String nombre(double valeur) {

        if (valeur == Math.floor(valeur)) {
            return String.valueOf((long) valeur);
        }

        return String.valueOf(valeur);
    }

    private static String echapper(String valeur) {

        if (valeur == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder(valeur.length());

        for (int i = 0; i < valeur.length(); i++) {

            char c = valeur.charAt(i);

            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '(':
                    sb.append("\\(");
                    break;
                case ')':
                    sb.append("\\)");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\%03o", (int) c));
                    } else if (ENCODEUR_CP1252.canEncode(c)) {
                        sb.append(c);
                    } else {
                        sb.append('?');
                    }
            }
        }

        return sb.toString();
    }

    private static String nomCachet(String nom) {

        if (nom == null || nom.isBlank()) {
            return "PHARMACIE";
        }

        String[] mots = nom.trim().split("\\s+");
        String court = mots[0];
        if (mots.length >= 2) {
            String deuxMots = mots[0] + " " + mots[1];
            if (deuxMots.length() <= 14) {
                court = deuxMots;
            }
        }

        return tronquer(court, 14);
    }

    private static String premiers(String valeur, int max) {

        if (valeur == null) {
            return "";
        }

        return valeur.length() <= max ? valeur : valeur.substring(0, max);
    }

    private static String tronquer(String valeur, int max) {

        if (valeur == null) {
            return "";
        }

        if (valeur.length() <= max) {
            return valeur;
        }

        return valeur.substring(0, max - 1) + "\u2026";
    }
}

package application.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.file.Files;
import java.util.List;

/**
 * Exporte une facture en PDF sans aucune dependance externe.
 *
 * <p>Le PDF est genere a la main (format standard), police de base
 * Helvetica / Helvetica-Bold, encodage WinAnsi (gestion des accents
 * francais). Structure : catalogue, pages, page A4, deux polices et un
 * unique flux de contenu, table d'xref correcte et trailer valide.</p>
 */
public final class FacturePdfUtil {

    private static final Charset CP1252 =
            Charset.forName("windows-1252");

    private static final CharsetEncoder ENCODEUR_CP1252 =
            CP1252.newEncoder();

    private FacturePdfUtil() {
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

        StringBuilder contenu = new StringBuilder();

        double y = 800;

        // -------------------------------------------------
        // EN-TETE : PHARMACIE (gauche) + REFERENCES (droite)
        // -------------------------------------------------

        contenu.append(texte(
                "F2", 18, 45, y,
                tronquer(nomPharmacie, 60)
        ));

        contenu.append(texte(
                "F1", 10, 45, y - 15,
                tronquer(adresse, 70)
        ));

        contenu.append(texte(
                "F1", 10, 45, y - 28,
                tronquer(telephone, 70)
        ));

        contenu.append(texte(
                "F1", 10, 400, y,
                "N\u00b0 vente   : "
                        + tronquer(numeroVente, 30)
        ));

        contenu.append(texte(
                "F1", 10, 400, y - 15,
                "N\u00b0 facture : "
                        + tronquer(numeroFacture, 30)
        ));

        contenu.append(texte(
                "F1", 10, 400, y - 28,
                "Date        : "
                        + tronquer(dateFacture, 20)
        ));

        y -= 55;

        // -------------------------------------------------
        // TITRE
        // -------------------------------------------------

        contenu.append(ligneHorizontale(45, y, 490, y));

        y -= 25;

        contenu.append(texte(
                "F2", 16, 45, y,
                "FACTURE"
        ));

        y -= 22;

        // -------------------------------------------------
        // CLIENT ET PHARMACIEN
        // -------------------------------------------------

        contenu.append(texte(
                "F1", 11, 45, y,
                "Client     : " + tronquer(client, 60)
        ));

        y -= 15;

        contenu.append(texte(
                "F1", 11, 45, y,
                "Pharmacien : " + tronquer(pharmacien, 50)
        ));

        y -= 35;

        // -------------------------------------------------
        // TABLEAU : EN-TETE DES COLONNES
        // -------------------------------------------------

        contenu.append(texte("F2", 10, 45, y,
                "D\u00e9signation"));
        contenu.append(texte("F2", 10, 360, y,
                "Qt\u00e9"));
        contenu.append(texte("F2", 10, 425, y,
                "P.U"));
        contenu.append(texte("F2", 10, 490, y,
                "Total"));

        y -= 14;

        contenu.append(ligneHorizontale(45, y, 490, y));

        y -= 14;

        // -------------------------------------------------
        // TABLEAU : LIGNES
        // -------------------------------------------------

        int affichees = 0;
        int maxLignes = 30;

        if (lignes != null) {

            for (Ligne ligne : lignes) {

                if (affichees >= maxLignes) {
                    break;
                }

                contenu.append(texte("F1", 10, 45, y,
                        tronquer(ligne.medicament, 52)));
                contenu.append(texte("F1", 10, 360, y,
                        ligne.quantite));
                contenu.append(texte("F1", 10, 425, y,
                        ligne.prixUnitaire));
                contenu.append(texte("F1", 10, 490, y,
                        ligne.total));

                y -= 15;
                affichees++;
            }

            if (lignes.size() > affichees) {
                contenu.append(texte("F1", 9, 45, y,
                        "(+" + (lignes.size() - affichees)
                                + " ligne(s) non affich\u00e9e(s)...)"));
                y -= 15;
            }
        }

        // -------------------------------------------------
        // TOTAL
        // -------------------------------------------------

        y -= 6;

        contenu.append(ligneHorizontale(45, y, 490, y));
        y -= 20;

        contenu.append(texte("F2", 12, 350, y,
                "MONTANT TOTAL"));
        contenu.append(texte("F2", 12, 490, y,
                tronquer(montantTotal, 25)));

        // -------------------------------------------------
        // PIED DE PAGE
        // -------------------------------------------------

        contenu.append(texte("F1", 8, 45, 60,
                "Document g\u00e9n\u00e9r\u00e9 par "
                        + tronquer(nomPharmacie, 60)
                        + " \u2013 facture "
                        + tronquer(numeroFacture, 25)));

        // -------------------------------------------------
        // ASSEMBLAGE DU DOCUMENT
        // -------------------------------------------------

        String contenuFinal = contenu.toString();
        byte[] contenuBytes = contenuFinal.getBytes(CP1252);

        StringBuilder doc = new StringBuilder();

        int[] offsets = new int[7];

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
                        + "<< /F1 4 0 R /F2 5 0 R >> >>\n")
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

        int xrefOffset = doc.length();

        doc.append("xref\n")
                .append("0 7\n")
                .append("0000000000 65535 f \n");

        for (int i = 1; i < 7; i++) {
            doc.append(String.format("%010d 00000 n \n",
                    offsets[i]));
        }

        doc.append("trailer\n")
                .append("<< /Size 7 /Root 1 0 R >>\n")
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

    private static String ligneHorizontale(
            double x1,
            double y1,
            double x2,
            double y2
    ) {

        return "0.7 w\n"
                + nombre(x1) + " " + nombre(y1) + " m "
                + nombre(x2) + " " + nombre(y2) + " l S\n";
    }

    // =========================================================
    // AIDES FORMAT / TEXTE
    // =========================================================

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
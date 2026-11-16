package application.util;

import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gère les images des médicaments : copie dans un dossier applicatif,
 * redimensionnement, chargement avec cache et image de secours.
 * La base ne stocke que le nom du fichier, jamais le binaire.
 */
public final class ImageStorage {

    public static final long POIDS_MAX_OCTETS = 5L * 1024 * 1024;
    public static final int DIMENSION_MAX = 600;
    public static final String IMAGE_PAR_DEFAUT = "/pictures/drugs.png";

    private static final Set<String> EXTENSIONS_ACCEPTEES =
            Set.of("png", "jpg", "jpeg", "gif", "bmp");

    private static final Path DOSSIER = Path.of(
            System.getProperty("user.home"), ".smart_pharmacy", "images", "medicaments");

    private static final Map<String, Image> CACHE = new ConcurrentHashMap<>();
    private static Image imageParDefaut;

    private ImageStorage() {}

    /**
     * Valide, redimensionne puis copie l'image dans le dossier applicatif.
     *
     * @return le nom du fichier créé, à enregistrer dans MEDICAMENT.IMAGE
     */
    public static String enregistrer(File source) throws IOException {
        if (source == null || !source.isFile()) {
            throw new IOException("Aucun fichier image sélectionné.");
        }
        if (source.length() > POIDS_MAX_OCTETS) {
            throw new IOException("L'image ne doit pas dépasser 5 Mo.");
        }
        String extension = extension(source.getName());
        if (!EXTENSIONS_ACCEPTEES.contains(extension)) {
            throw new IOException("Format non supporté : utilisez PNG, JPG, GIF ou BMP.");
        }

        BufferedImage image = ImageIO.read(source);
        if (image == null) {
            throw new IOException("Le fichier sélectionné n'est pas une image valide.");
        }

        BufferedImage redimensionnee = redimensionner(image);
        Files.createDirectories(DOSSIER);

        String nomFichier = "med_" + UUID.randomUUID().toString().replace("-", "") + ".png";
        Path cible = DOSSIER.resolve(nomFichier);
        if (!ImageIO.write(redimensionnee, "png", cible.toFile())) {
            throw new IOException("Impossible d'enregistrer l'image.");
        }
        return nomFichier;
    }

    /** Charge une image du dossier applicatif, ou l'image par défaut. */
    public static Image charger(String nomFichier) {
        if (nomFichier == null || nomFichier.isBlank()) {
            return imageParDefaut();
        }

        String nom = nomSecurise(nomFichier);
        if (nom.isEmpty()) {
            return imageParDefaut();
        }

        Image enCache = CACHE.get(nom);
        if (enCache != null) {
            return enCache;
        }

        Path fichier = DOSSIER.resolve(nom);
        Image image = null;
        if (Files.isRegularFile(fichier)) {
            image = new Image(fichier.toUri().toString());
            if (image.isError()) {
                image = null;
            }
        }
        if (image == null) {
            image = imageParDefaut();
        }
        if (image != null) {
            CACHE.put(nom, image);
        }
        return image;
    }

    /** Aperçu immédiat d'un fichier choisi, avant sa copie définitive. */
    public static Image chargerFichier(File fichier) {
        return fichier == null ? imageParDefaut() : new Image(fichier.toURI().toString());
    }

    /** Supprime le fichier image du dossier applicatif (silencieux si absent). */
    public static void supprimer(String nomFichier) {
        if (nomFichier == null || nomFichier.isBlank()) {
            return;
        }
        String nom = nomSecurise(nomFichier);
        if (nom.isEmpty()) {
            return;
        }
        CACHE.remove(nom);
        try {
            Files.deleteIfExists(DOSSIER.resolve(nom));
        } catch (IOException e) {
            Log.erreur("Impossible de supprimer l'image " + nom, e);
        }
    }

    public static Image imageParDefaut() {
        if (imageParDefaut == null) {
            try (InputStream in = ouvrirRessourceParDefaut()) {
                if (in != null) {
                    Image image = new Image(in);
                    if (!image.isError()) {
                        imageParDefaut = image;
                    }
                }
            } catch (IOException e) {
                Log.erreur("Impossible de charger l'image par défaut", e);
            }
        }
        return imageParDefaut;
    }

    private static InputStream ouvrirRessourceParDefaut() {
        InputStream in = ImageStorage.class.getResourceAsStream(IMAGE_PAR_DEFAUT);
        if (in == null) {
            // En développement, les ressources sont parfois uniquement sur le classpath.
            in = ClassLoader.getSystemResourceAsStream(IMAGE_PAR_DEFAUT.substring(1));
        }
        return in;
    }

    private static BufferedImage redimensionner(BufferedImage source) {
        int largeur = source.getWidth();
        int hauteur = source.getHeight();
        double ratio = Math.min(1.0, (double) DIMENSION_MAX / Math.max(largeur, hauteur));

        int nouvelleLargeur = Math.max(1, (int) Math.round(largeur * ratio));
        int nouvelleHauteur = Math.max(1, (int) Math.round(hauteur * ratio));
        // Toujours recopier dans un TYPE_INT_ARGB : garantit un PNG écrivable
        // quels que soient le modèle couleur et le format d'origine.
        BufferedImage cible = new BufferedImage(
                nouvelleLargeur, nouvelleHauteur, BufferedImage.TYPE_INT_ARGB);

        Graphics2D graphics = cible.createGraphics();
        try {
            graphics.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.setRenderingHint(
                    RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(source, 0, 0, nouvelleLargeur, nouvelleHauteur, null);
        } finally {
            graphics.dispose();
        }
        return cible;
    }

    private static String extension(String nomFichier) {
        int point = nomFichier.lastIndexOf('.');
        return point < 0 ? "" : nomFichier.substring(point + 1).toLowerCase();
    }

    /** Empêche toute sortie du dossier applicatif (chemin relatif, ../, etc.). */
    private static String nomSecurise(String nomFichier) {
        try {
            Path nom = Path.of(nomFichier).getFileName();
            return nom == null ? "" : nom.toString();
        } catch (RuntimeException e) {
            return "";
        }
    }
}

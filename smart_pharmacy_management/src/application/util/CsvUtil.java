package application.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Écrit un CSV lisible par Excel : séparateur point-virgule, BOM UTF-8 pour
 * les accents, nombres à virgule et échappement des valeurs contenant le
 * séparateur ou des guillemets.
 */
public final class CsvUtil {

    // Caractères qui peuvent transformer une cellule en formule dans Excel.
    private static final String CARACTERES_FORMULE = "=+-@\t\r";

    private CsvUtil() {}

    public static void ecrire(Path fichier, List<String[]> lignes) throws IOException {
        StringBuilder contenu = new StringBuilder("\uFEFF");
        for (String[] ligne : lignes) {
            for (int i = 0; i < ligne.length; i++) {
                if (i > 0) contenu.append(';');
                contenu.append(echapper(ligne[i]));
            }
            contenu.append("\r\n");
        }
        Files.writeString(fichier, contenu.toString(), StandardCharsets.UTF_8);
    }

    /** Formate un nombre décimal avec la virgule, comme Excel en français. */
    public static String nombre(double valeur) {
        return String.format(Locale.FRENCH, "%.2f", valeur);
    }

    static String echapper(String valeur) {
        String texte = neutraliserFormule(valeur == null ? "" : valeur);
        if (texte.indexOf(';') >= 0 || texte.indexOf('"') >= 0
                || texte.indexOf('\n') >= 0 || texte.indexOf('\r') >= 0) {
            return "\"" + texte.replace("\"", "\"\"") + "\"";
        }
        return texte;
    }

    // Une cellule qui commence par =, +, -, @, tabulation ou retour chariot
    // est préfixée par une apostrophe pour qu'Excel l'affiche comme du texte.
    private static String neutraliserFormule(String texte) {
        for (int i = 0; i < texte.length(); i++) {
            char c = texte.charAt(i);
            if (c == ' ' || c == '\u00A0') continue;
            if (CARACTERES_FORMULE.indexOf(c) >= 0) {
                return "'" + texte;
            }
            break;
        }
        return texte;
    }
}

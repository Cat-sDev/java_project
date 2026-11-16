package application.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Écrit un CSV lisible par Excel : séparateur point-virgule, BOM UTF-8 pour
 * les accents et échappement des valeurs contenant le séparateur ou des
 * guillemets.
 */
public final class CsvUtil {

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

    private static String echapper(String valeur) {
        String texte = valeur == null ? "" : valeur;
        if (texte.contains(";") || texte.contains("\"")
                || texte.contains("\n") || texte.contains("\r")) {
            return "\"" + texte.replace("\"", "\"\"") + "\"";
        }
        return texte;
    }
}

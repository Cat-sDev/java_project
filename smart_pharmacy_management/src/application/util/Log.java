package application.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Journalisation très légère sur la console (aucune dépendance).
 *
 * <p>Désactivable au lancement : {@code -Dlog.verbose=false}.
 * Niveaux : navigation de fenêtres (page), actions (info), erreurs (erreur).
 */
public final class Log {

    private static final boolean ACTIF =
            !"false".equalsIgnoreCase(System.getProperty("log.verbose", "true"));

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private Log() {}

    public static boolean actif() {
        return ACTIF;
    }

    public static void page(String message) {
        ecrire(System.out, "NAVIGATION", message, null);
    }

    public static void info(String message) {
        ecrire(System.out, "INFO", message, null);
    }

    public static void alerte(String message) {
        ecrire(System.out, "ALERTE", message, null);
    }

    public static void erreur(String message) {
        ecrire(System.err, "ERREUR", message, null);
    }

    public static void erreur(String message, Throwable cause) {
        ecrire(System.err, "ERREUR", message, cause);
    }

    private static void ecrire(java.io.PrintStream flux, String niveau, String message, Throwable cause) {
        if (!ACTIF) {
            return;
        }
        flux.println("[" + LocalDateTime.now().format(FORMAT) + "] [" + niveau + "] " + message);
        if (cause != null) {
            cause.printStackTrace(flux);
        }
    }
}
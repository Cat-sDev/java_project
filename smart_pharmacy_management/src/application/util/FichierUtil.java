package application.util;

import javafx.application.Platform;

import java.awt.Desktop;
import java.nio.file.Path;

public final class FichierUtil {

    private FichierUtil() {}

    public static void ouvrir(Path fichier) {
        if (fichier == null) return;

        if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
            AlertUtil.info("Fichier enregistré ici :\n" + fichier.toAbsolutePath());
            return;
        }

        Thread ouvreur = new Thread(() -> {
            try {
                Desktop.getDesktop().open(fichier.toFile());
            } catch (Exception e) {
                Platform.runLater(() -> AlertUtil.erreur(
                        "Impossible d'ouvrir le fichier : " + e.getMessage()));
            }
        }, "ouverture-fichier");
        ouvreur.setDaemon(true);
        ouvreur.start();
    }
}

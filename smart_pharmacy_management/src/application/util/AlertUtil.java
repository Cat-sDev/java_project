package application.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.Optional;

public final class AlertUtil {

    private AlertUtil() {}

    public static void erreur(String message) {
        Log.erreur(message);
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    public static void info(String message) {
        Log.info(message);
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public static boolean confirmer(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        Optional<ButtonType> resultat = alert.showAndWait();
        return resultat.isPresent() && resultat.get() == ButtonType.OK;
    }
}
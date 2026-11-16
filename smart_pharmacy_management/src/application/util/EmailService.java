package application.util;

import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Envoi d'emails de réinitialisation de mot de passe.
 *
 * Deux modes :
 *  - SMTP via Jakarta Mail si les identifiants sont configurés (voir
 *    email.properties ou les variables d'environnement SMTP_HOST, SMTP_PORT,
 *    SMTP_USER, SMTP_PASSWORD, SMTP_FROM, SMTP_FROM_NAME) ;
 *  - simulation sinon : le token est affiché dans une alerte JavaFX, ce qui
 *    permet de tester le flux complet sans configurer de serveur SMTP.
 */
public class EmailService {

    private static volatile EmailService instance = new EmailService();

    /**
     * À appeler au démarrage de l'application : choisit l'implémentation réelle
     * (SMTP) ou la simulation selon la configuration.
     */
    public static void initialiser() {
        Properties props = new Properties();
        try (InputStream in = EmailService.class.getResourceAsStream("/email.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            Log.alerte("Impossible de lire email.properties : " + e.getMessage());
        }

        String host = valeur("SMTP_HOST", props, "smtp.host", "smtp.gmail.com");
        int port = lireEntier(valeur("SMTP_PORT", props, "smtp.port", "587"), 587);
        String utilisateur = valeur("SMTP_USER", props, "smtp.user", "");
        String motDePasse = valeur("SMTP_PASSWORD", props, "smtp.password", "");
        String expediteurEmail = valeur("SMTP_FROM", props, "smtp.from", utilisateur);
        String expediteurNom = valeur("SMTP_FROM_NAME", props, "smtp.from.name", "Tawfekh Pharmacie");

        boolean actif = !host.isBlank() && !utilisateur.isBlank() && !motDePasse.isBlank();
        if ("false".equalsIgnoreCase(props.getProperty("smtp.enabled", "").trim())) {
            actif = false;
        }

        if (actif) {
            instance = new SmtpEmailService(host, port, utilisateur, motDePasse,
                    expediteurEmail.isBlank() ? utilisateur : expediteurEmail, expediteurNom);
            Log.info("Envoi d'emails activé via SMTP (" + host + ":" + port
                    + ", expéditeur : " + (expediteurEmail.isBlank() ? utilisateur : expediteurEmail) + ").");
        } else {
            instance = new EmailService();
            Log.info("Envoi d'emails non configuré : mode simulation (le code s'affiche dans une alerte).");
        }
    }

    private static String valeur(String variableEnv, Properties props, String cle, String defaut) {
        String valeur = System.getenv(variableEnv);
        if (valeur == null || valeur.isBlank()) {
            valeur = props.getProperty(cle, "");
        }
        valeur = valeur == null ? "" : valeur.trim();
        return valeur.isEmpty() ? defaut : valeur;
    }

    private static int lireEntier(String valeur, int defaut) {
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            return defaut;
        }
    }

    public static void definir(EmailService service) {
        if (service != null) {
            instance = service;
        }
    }

    public static EmailService getInstance() {
        return instance;
    }

    public void envoyerReinitialisation(String destinataire, String tokenClair) {
        String message = "Réinitialisation de votre mot de passe Tawfekh Pharmacie\n\n" +
                "Votre code de réinitialisation est : " + tokenClair + "\n" +
                "Ce code expire dans 30 minutes.\n\n" +
                "Si vous n'êtes pas à l'origine de cette demande, ignorez ce message.";
        if (Platform.isFxApplicationThread()) {
            afficherAlerte(destinataire, message);
        } else {
            Platform.runLater(() -> afficherAlerte(destinataire, message));
        }
    }

    private void afficherAlerte(String destinataire, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Code de réinitialisation");
        alert.setHeaderText("Envoi simulé à : " + destinataire);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

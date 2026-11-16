package application.controller;

import application.exception.DAOException;
import application.service.MotDePasseService;
import application.util.AlertUtil;
import application.util.SceneUtil;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;

import java.net.URL;
import java.util.ResourceBundle;

public class MotDePasseOublieController implements Initializable {

    @FXML private TextField champEmail;
    @FXML private Button boutonDemander;
    @FXML private Hyperlink retourConnexion;
    @FXML private Hyperlink jaiUnCode;
    @FXML private Label labelErreur;
    @FXML private Pane rootPane;

    private final MotDePasseService motDePasseService = new MotDePasseService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        boutonDemander.setOnAction(event -> demanderReinitialisation());
        retourConnexion.setOnAction(event -> retourConnexion());
    }

    private void demanderReinitialisation() {
        String email = champEmail.getText();
        if (email == null || email.isBlank()) {
            afficherErreur("Veuillez renseigner votre adresse email.");
            return;
        }

        cacherErreur();
        boutonDemander.setDisable(true);
        boutonDemander.setText("Envoi en cours...");

        // L'envoi SMTP peut prendre plusieurs secondes : on l'exécute hors du
        // thread JavaFX pour ne jamais figer l'interface.
        Task<Void> tache = new Task<>() {
            @Override
            protected Void call() {
                motDePasseService.demanderReinitialisation(email);
                return null;
            }
        };

        tache.setOnSucceeded(e -> {
            restaurerBouton();
            afficherSucces("Un code de réinitialisation a été envoyé à " + email.trim() + ".");
            champEmail.clear();
            ouvrirSaisieCode();
        });

        tache.setOnFailed(e -> {
            restaurerBouton();
            Throwable erreur = tache.getException();
            afficherErreur(erreur instanceof DAOException
                    ? erreur.getMessage()
                    : "Erreur lors de l'envoi de l'email : " + erreur.getMessage());
        });

        Thread thread = new Thread(tache, "envoi-email-reinitialisation");
        thread.setDaemon(true);
        thread.start();
    }

    private void restaurerBouton() {
        boutonDemander.setDisable(false);
        boutonDemander.setText("Demander la réinitialisation");
    }

    @FXML
    private void ouvrirSaisieCode() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(rootPane),
                    SceneUtil.BASE_FXML + "nouveau_mot_de_passe.fxml",
                    "Tawfekh Pharmacie - Nouveau mot de passe");
        } catch (Exception e) {
            afficherErreur("Erreur lors du chargement de la saisie du code : " + e.getMessage());
        }
    }

    @FXML
    private void retourConnexion() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(rootPane),
                    SceneUtil.BASE_FXML + "login.fxml", "Tawfekh Pharmacie - Connexion");
        } catch (Exception e) {
            afficherErreur("Erreur lors du retour à la connexion : " + e.getMessage());
        }
    }

    private void afficherErreur(String message) {
        labelErreur.setText(message);
        labelErreur.setVisible(true);
        labelErreur.setManaged(true);
    }

    private void cacherErreur() {
        labelErreur.setVisible(false);
        labelErreur.setManaged(false);
    }

    private void afficherSucces(String message) {
        AlertUtil.info(message);
    }
}

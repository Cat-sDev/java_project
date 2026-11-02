package application.controller;

import application.exception.DAOException;
import application.model.Utilisateur;
import application.service.MotDePasseService;
import application.service.UtilisateurService;
import application.util.AlertUtil;
import application.util.SceneUtil;
import application.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;

import java.net.URL;
import java.util.ResourceBundle;

public class NouveauMotDePasseController implements Initializable {

    @FXML private TextField champToken;
    @FXML private PasswordField champMotDePasse;
    @FXML private PasswordField champConfirmation;
    @FXML private Button boutonReinitialiser;
    @FXML private Hyperlink retourConnexion;
    @FXML private Label labelErreur;
    @FXML private Pane rootPane;

    private final MotDePasseService motDePasseService = new MotDePasseService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        boutonReinitialiser.setOnAction(event -> reinitialiser());
        retourConnexion.setOnAction(event -> retourConnexion());
    }

    private void reinitialiser() {
        String token = champToken.getText();
        String motDePasse = champMotDePasse.getText();
        String confirmation = champConfirmation.getText();

        if (token == null || token.isBlank()
                || motDePasse == null || motDePasse.isBlank()
                || confirmation == null || confirmation.isBlank()) {
            afficherErreur("Tous les champs sont obligatoires.");
            return;
        }

        if (!motDePasse.equals(confirmation)) {
            afficherErreur("Le mot de passe et sa confirmation ne correspondent pas.");
            return;
        }

        try {
            motDePasseService.reinitialiser(token, motDePasse);
            AlertUtil.info("Votre mot de passe a été réinitialisé avec succès. Vous pouvez vous connecter.");
            retourConnexion();
        } catch (DAOException e) {
            afficherErreur(e.getMessage());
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
}

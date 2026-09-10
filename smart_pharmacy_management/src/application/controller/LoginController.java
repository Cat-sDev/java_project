package application.controller;

import application.model.Utilisateur;
import application.service.AuthService;
import application.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label labelErreur;

    private final AuthService authService = new AuthService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loginButton.setOnAction(event -> {
            String email = usernameField.getText();
            String motDePasse = passwordField.getText();

            Utilisateur utilisateur = authService.seConnecter(email, motDePasse);

            if (utilisateur == null) {
                labelErreur.setText("Identifiants incorrects.");
                return;
            }

            SessionManager.connecter(utilisateur);
            // TODO: charger main_layout.fxml et fermer la fenêtre de login
        });
    }
}
package application.controller;

import application.model.Utilisateur;
import application.service.AuthService;
import application.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label labelErreur;

    private final AuthService authService = new AuthService();

//    @Override
//    public void initialize(URL url, ResourceBundle resourceBundle) {
//        loginButton.setOnAction(event -> {
//            String email = usernameField.getText();
//            String motDePasse = passwordField.getText();
//
////            try {
////                Utilisateur utilisateur = authService.seConnecter(email, motDePasse);
////
////                if (utilisateur == null) {
////                    afficherErreur("Identifiants incorrects.");
////                    return;
////                }
////
////                SessionManager.connecter(utilisateur);
////                // TODO: charger main_layout.fxml et fermer la fenêtre de login
////            } catch (Exception e) {
////                afficherErreur(e.getMessage() != null ? e.getMessage() : "Une erreur est survenue.");
////            }
//        });
//    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        AuthService authService = new AuthService();

        loginButton.setOnAction(event -> {
            String email = usernameField.getText();
            String motDePasse = passwordField.getText();

            Utilisateur utilisateur = authService.seConnecter(email, motDePasse);

            if (utilisateur == null) {
                // TODO: afficher un message d'erreur dans l'interface (ex. un Label caché
                // rendu visible, plutôt qu'une simple exception).
                System.out.println("Identifiants incorrects");
                return;
            }

            SessionManager.connecter(utilisateur);
            System.out.println("Connecté en tant que : " + utilisateur.getRole());

            try {
                Parent root = FXMLLoader.load(getClass().getResource("/ressources/com/pharmacy/fxml/main_layout.fxml"));
                Scene scene = new Scene(root, 1400, 900);
                var css = getClass().getResource("/ressources/com/pharmacy/css/style.css");
                if (css != null) scene.getStylesheets().add(css.toString());
                Stage stage = (Stage) loginButton.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("Smart Pharmacy");
                stage.show();
            } catch (Exception e) {
                afficherErreur("Erreur de chargement de l'application : " + e.getMessage());
            }

        });
    }
    private void afficherErreur(String message) {
        labelErreur.setText(message);
        labelErreur.setVisible(true);
        labelErreur.setManaged(true);
    }
}
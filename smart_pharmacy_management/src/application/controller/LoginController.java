package application.controller;

import application.exception.DAOException;
import application.model.Utilisateur;
import application.service.AuthService;
import application.service.JournalActiviteService;
import application.util.Log;
import application.util.ParametresAffichage;
import application.util.SceneUtil;
import application.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;

import java.net.URL;
import java.util.ResourceBundle;


public class LoginController implements Initializable {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label labelErreur;
    @FXML private Pane rootPane;
    @FXML private Hyperlink signUpButton;
    @FXML private Hyperlink returnHome;
    @FXML private Hyperlink motDePasseOublieButton;
    @FXML private ComboBox<ParametresAffichage.TailleTexte> selecteurTailleTexte;

    private final AuthService authService = new AuthService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ParametresAffichage.configurerSelecteur(selecteurTailleTexte);

        AuthService authService = new AuthService();

        loginButton.setOnAction(event -> {
        tenterConnexion();
        });
    }

    private void tenterConnexion() {
        String email = emailField.getText();
        String motDePasse = passwordField.getText();

        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            afficherErreur("Veuillez renseigner votre nom d'utilisateur et votre mot de passe.");
            return;
        }

        Utilisateur utilisateur;
        try {
            utilisateur = authService.seConnecter(email, motDePasse);
        } catch (DAOException e) {
            Log.alerte("Connexion refusée : " + email + " — " + e.getMessage());
            afficherErreur(e.getMessage());
            return;
        }

        if (utilisateur == null) {
            Log.alerte("Échec de connexion (identifiant ou mot de passe incorrect) : \"" + email + "\"");
            afficherErreur("Identifiant ou mot de passe incorrect.");
            return;
        }

        SessionManager.connecter(utilisateur);
        Log.info("Connexion : " + utilisateur.getPrenom() + " " + utilisateur.getNom()
                + " (" + utilisateur.getRole() + ")");
        journalActiviteService.enregistrer("Connexion (" + utilisateur.getRole() + ")");
        rediriger(utilisateur);
    }
    private void rediriger(Utilisateur utilisateur) {
        if ("Client".equals(utilisateur.getRole())) {
            chargerScene("/ressources/com/pharmacy/fxml/public_home.fxml", "Tawfekh Pharmacie - Espace public");
        } else {
            chargerScene("/ressources/com/pharmacy/fxml/main_layout.fxml", "Tawfekh Pharmacie - Espace professionnel");
        }
    }

    @FXML
    private void ouvrirInscription() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(signUpButton),
                    SceneUtil.BASE_FXML + "register.fxml", "Tawfekh Pharmacie - Créer un compte");
        } catch (Exception e) {
            afficherErreur("Erreur lors du chargement de l'inscription : " + e.getMessage());
        }
    }

    @FXML
    private void ouvrirMotDePasseOublie() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(motDePasseOublieButton),
                    SceneUtil.BASE_FXML + "mot_de_passe_oublie.fxml", "Tawfekh Pharmacie - Mot de passe oublié");
        } catch (Exception e) {
            afficherErreur("Erreur lors du chargement de la réinitialisation : " + e.getMessage());
        }
    }

    @FXML
    private void returnToHome() {
        try{
            chargerScene("/ressources/com/pharmacy/fxml/public_home.fxml", "Tawfekh Pharmacie - Espace public");
        } catch (Exception e) {
            afficherErreur("Erreur lors du chargement de la page d'accueil : "+e.getMessage());
        }
    }

    private void chargerScene(String cheminFxml, String titre) {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(rootPane), cheminFxml, titre);
        } catch (Exception e) {
            afficherErreur("Erreur lors du chargement de l'espace : " + e.getMessage());
        }
    }
    private void afficherErreur(String message) {
        labelErreur.setText(message);
        labelErreur.setVisible(true);
        labelErreur.setManaged(true);
        System.out.println("Erreur: " + message);
    }




}
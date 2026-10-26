package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.service.ClientService;
import application.service.JournalActiviteService;
import application.util.SceneUtil;
import application.util.SessionManager;

import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML private TextField champPrenom;
    @FXML private TextField champNom;
    @FXML private TextField champEmail;
    @FXML private TextField champTelephone;
    @FXML private TextField champAdresse;
    @FXML private PasswordField champMotDePasse;
    @FXML private PasswordField champConfirmation;
    @FXML private Label labelErreur;
    @FXML private Button boutonCreer;

    private final ClientService clientService = new ClientService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    @FXML
    private void creerCompte() {
        if (!champMotDePasse.getText().equals(champConfirmation.getText())) {
            labelErreur.setText("Les mots de passe ne correspondent pas.");
            return;
        }

        try {
            Client client = new Client();
            client.setPrenom(champPrenom.getText());
            client.setNom(champNom.getText());
            client.setEmail(champEmail.getText());
            client.setTelephone(champTelephone.getText());
            client.setAdresse(champAdresse.getText());
            client.setMotDePasse(champMotDePasse.getText());

            Client clientCree = clientService.inscrire(client);

            SessionManager.connecter(clientCree);
            journalActiviteService.enregistrer("Inscription client");

            SceneUtil.afficher(SceneUtil.stageDe(boutonCreer),
                    SceneUtil.BASE_FXML + "public_home.fxml", "Rahma Pharmacie - Espace public");

        } catch (DAOException e) {
            labelErreur.setText(e.getMessage());
        } catch (Exception e) {
            labelErreur.setText("Erreur lors de la création du compte : " + e.getMessage());
        }
    }

    @FXML
    private void retourConnexion() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(boutonCreer),
                    SceneUtil.BASE_FXML + "login.fxml", "Rahma Pharmacie - Connexion");
        } catch (Exception e) {
            labelErreur.setText("Erreur : " + e.getMessage());
        }
    }
}

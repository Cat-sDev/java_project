package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.service.ClientService;
import application.util.Log;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientRapideController implements Initializable {

    @FXML private TextField champPrenom;
    @FXML private TextField champNom;
    @FXML private TextField champTelephone;
    @FXML private Label labelErreur;

    private final ClientService clientService = new ClientService();

    private Client client;
    private boolean existant;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture du formulaire : Nouveau client comptoir");
    }

    @FXML
    private void enregistrer() {
        labelErreur.setText("");
        try {
            Client trouve = clientService.trouverParTelephone(champTelephone.getText());
            if (trouve != null) {
                client = trouve;
                existant = true;
                fermerFenetre();
                return;
            }

            Client nouveau = new Client();
            nouveau.setPrenom(champPrenom.getText());
            nouveau.setNom(champNom.getText());
            nouveau.setTelephone(champTelephone.getText());
            client = clientService.ajouterClientComptoir(nouveau);
            fermerFenetre();
        } catch (DAOException e) {
            labelErreur.setText(e.getMessage());
        }
    }

    @FXML
    private void annuler() {
        client = null;
        fermerFenetre();
    }

    public Client getClient() {
        return client;
    }

    public boolean estExistant() {
        return existant;
    }

    private void fermerFenetre() {
        ((Stage) champPrenom.getScene().getWindow()).close();
    }
}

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

public class ClientFormController implements Initializable {

    @FXML private Label titreFormulaire;
    @FXML private TextField champPrenom;
    @FXML private TextField champNom;
    @FXML private TextField champEmail;
    @FXML private TextField champTelephone;
    @FXML private TextField champAdresse;
    @FXML private Label labelErreur;

    private final ClientService clientService = new ClientService();
    private Client clientEnCours;
    private Runnable surEnregistrement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture du formulaire : Client");
    }

    public void initialiser(Client client, Runnable surEnregistrement) {
        this.clientEnCours = client;
        this.surEnregistrement = surEnregistrement;

        titreFormulaire.setText("Modifier le Client");
        champPrenom.setText(client.getPrenom());
        champNom.setText(client.getNom());
        champEmail.setText(client.getEmail());
        champTelephone.setText(client.getTelephone());
        champAdresse.setText(client.getAdresse());
    }

    @FXML
    private void enregistrer() {
        if (clientEnCours == null) {
            labelErreur.setText("Client indisponible : rechargez la page.");
            return;
        }
        try {
            clientEnCours.setPrenom(champPrenom.getText());
            clientEnCours.setNom(champNom.getText());
            clientEnCours.setEmail(valeurOuNull(champEmail.getText()));
            clientEnCours.setTelephone(champTelephone.getText());
            clientEnCours.setAdresse(valeurOuNull(champAdresse.getText()));

            clientService.modifier(clientEnCours);
            surEnregistrement.run();
            fermerFenetre();
        } catch (DAOException e) {
            labelErreur.setText(e.getMessage());
        }
    }

    @FXML
    private void annuler() {
        fermerFenetre();
    }

    private String valeurOuNull(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur.trim();
    }

    private void fermerFenetre() {
        ((Stage) champNom.getScene().getWindow()).close();
    }
}

package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.service.ClientService;
import application.util.AlertUtil;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class ProfilClientController implements Initializable {

    @FXML private TextField champPrenom;
    @FXML private TextField champNom;
    @FXML private TextField champEmail;
    @FXML private TextField champTelephone;
    @FXML private TextField champAdresse;
    @FXML private Label labelErreur;

    private final ClientService clientService = new ClientService();
    private Client profil;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        charger();
    }

    private void charger() {
        try {
            profil = clientService.trouverMonProfil();
            champPrenom.setText(profil.getPrenom());
            champNom.setText(profil.getNom());
            champEmail.setText(profil.getEmail());
            champTelephone.setText(profil.getTelephone());
            champAdresse.setText(profil.getAdresse());
            labelErreur.setText("");
        } catch (DAOException e) {
            labelErreur.setText(e.getMessage());
        }
    }

    @FXML
    private void enregistrer() {
        if (profil == null) {
            labelErreur.setText("Profil indisponible : rechargez la page.");
            return;
        }
        try {
            profil.setPrenom(champPrenom.getText());
            profil.setNom(champNom.getText());
            profil.setEmail(champEmail.getText());
            profil.setTelephone(champTelephone.getText());
            profil.setAdresse(champAdresse.getText());

            clientService.modifierMonProfil(profil);
            labelErreur.setText("");
            if (MainLayoutController.getInstance() != null) {
                MainLayoutController.getInstance().actualiserUtilisateurConnecte();
            }
            AlertUtil.info("Votre profil a été mis à jour.");
            charger();
        } catch (DAOException e) {
            labelErreur.setText(e.getMessage());
        }
    }

    @FXML
    private void reinitialiser() {
        charger();
    }
}

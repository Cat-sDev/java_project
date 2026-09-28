package application.controller;

import application.model.Fournisseur;
import application.service.FournisseurService;
import application.util.Log;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class FournisseurFormController implements Initializable {

    @FXML private Label titreFormulaire;
    @FXML private TextField champNomEntreprise;
    @FXML private TextField champNomResponsable;
    @FXML private TextField champTelephone;
    @FXML private TextField champEmail;
    @FXML private TextField champAdresse;
    @FXML private Label labelErreur;

    private final FournisseurService fournisseurService = new FournisseurService();

    private Fournisseur fournisseurEnCours;
    private Runnable surEnregistrement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture du formulaire : Fournisseur");
        // rien à préremplir ici : tout se passe dans initialiser(), appelé après le chargement du FXML
    }

    public void initialiser(Fournisseur fournisseur, Runnable surEnregistrement) {
        this.fournisseurEnCours = fournisseur;
        this.surEnregistrement = surEnregistrement;

        if (fournisseur != null) {
            titreFormulaire.setText("Modifier le fournisseur");
            champNomEntreprise.setText(fournisseur.getNomEntrepriseFournisseur());
            champNomResponsable.setText(fournisseur.getNomResponsableFournisseur());
            champTelephone.setText(fournisseur.getTelephoneFournisseur());
            champEmail.setText(fournisseur.getEmailFournisseur());
            champAdresse.setText(fournisseur.getAdresseFournisseur());
        }
    }

    @FXML
    private void enregistrer() {
        try {
            Fournisseur fournisseur = fournisseurEnCours != null ? fournisseurEnCours : new Fournisseur();

            fournisseur.setNomEntrepriseFournisseur(champNomEntreprise.getText());
            fournisseur.setNomResponsableFournisseur(champNomResponsable.getText());
            fournisseur.setTelephoneFournisseur(champTelephone.getText());
            fournisseur.setEmailFournisseur(champEmail.getText());
            fournisseur.setAdresseFournisseur(champAdresse.getText());

            if (fournisseurEnCours == null) {
                fournisseurService.ajouter(fournisseur);
            } else {
                fournisseurService.modifier(fournisseur);
            }

            surEnregistrement.run(); // rafraîchit le tableau dans FournisseurController
            fermerFenetre();

        } catch (Exception e) {
            labelErreur.setText(e.getMessage());
        }
    }

    @FXML
    private void annuler() {
        fermerFenetre();
    }

    private void fermerFenetre() {
        ((Stage) champNomEntreprise.getScene().getWindow()).close();
    }
}
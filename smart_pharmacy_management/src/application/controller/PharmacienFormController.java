package application.controller;

import application.exception.DAOException;
import application.model.Pharmacien;
import application.service.UtilisateurService;
import application.util.Log;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class PharmacienFormController implements Initializable {

    @FXML private Label titreFormulaire;
    @FXML private TextField champPrenom;
    @FXML private TextField champNom;
    @FXML private TextField champTelephone;
    @FXML private TextField champNumeroOrdre;
    @FXML private DatePicker datePickerEmbauche;
    @FXML private Label labelMotDePasse;
    @FXML private PasswordField champMotDePasse;
    @FXML private Label labelErreur;

    private final UtilisateurService utilisateurService = new UtilisateurService();
    private Pharmacien pharmacienEnCours; // null = mode ajout
    private Runnable surEnregistrement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture du formulaire : Pharmacien");
        datePickerEmbauche.setValue(LocalDate.now()); // valeur par défaut : aujourd'hui
    }

    public void initialiser(Pharmacien pharmacien, Runnable surEnregistrement) {
        this.pharmacienEnCours = pharmacien;
        this.surEnregistrement = surEnregistrement;

        if (pharmacien != null) {
            titreFormulaire.setText("Modifier le pharmacien");
            champPrenom.setText(pharmacien.getPrenom());
            champNom.setText(pharmacien.getNom());
            champTelephone.setText(pharmacien.getTelephone());
            champNumeroOrdre.setText(pharmacien.getNumeroOrdre());
            datePickerEmbauche.setValue(pharmacien.getDateDEmbauche().toLocalDate());

            // En modification : email fixé à la création, mot de passe non modifiable ici
            // (pas d'écran de changement de mot de passe, décision prise plus tôt).
            champMotDePasse.setDisable(true);
            champMotDePasse.setPromptText("Non modifiable");
            labelMotDePasse.setText("Mot de passe (fixé à la création)");
        }
    }

    @FXML
    private void enregistrer() {
        try {
            if (pharmacienEnCours == null) {
                Pharmacien pharmacien = new Pharmacien();
                pharmacien.setPrenom(champPrenom.getText());
                pharmacien.setNom(champNom.getText());
                pharmacien.setTelephone(champTelephone.getText());
                pharmacien.setNumeroOrdre(champNumeroOrdre.getText());
                pharmacien.setDateDEmbauche(Date.valueOf(datePickerEmbauche.getValue()));

                String emailGenere = utilisateurService.creerComptePharmacien(pharmacien, champMotDePasse.getText());

                new Alert(Alert.AlertType.INFORMATION,
                        "Pharmacien créé.\n\nIdentifiants à communiquer :\nEmail : " + emailGenere +
                                "\nMot de passe : " + champMotDePasse.getText()).showAndWait();

            } else {
                pharmacienEnCours.setPrenom(champPrenom.getText());
                pharmacienEnCours.setNom(champNom.getText());
                pharmacienEnCours.setTelephone(champTelephone.getText());
                pharmacienEnCours.setNumeroOrdre(champNumeroOrdre.getText());
                pharmacienEnCours.setDateDEmbauche(Date.valueOf(datePickerEmbauche.getValue()));

                utilisateurService.modifierComptePharmacien(pharmacienEnCours);
            }

            surEnregistrement.run();
            fermerFenetre();

        } catch (DAOException e) {
            labelErreur.setText(e.getMessage());
        } catch (NullPointerException e) {
            labelErreur.setText("Veuillez renseigner la date d'embauche.");
        }
    }

    @FXML
    private void annuler() {
        fermerFenetre();
    }

    private void fermerFenetre() {
        ((Stage) champNom.getScene().getWindow()).close();
    }
}
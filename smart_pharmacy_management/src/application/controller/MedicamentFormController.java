package application.controller;

import application.dao.FournisseurDAOImp;
import application.dao.impl.FournisseurDAO;
import application.model.Categorie;
import application.model.Fournisseur;
import application.model.Medicament;
import application.service.CategorieService;
import application.service.MedicamentService;
import application.service.StockService;
import application.util.Log;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.Date;
import java.util.ResourceBundle;

public class MedicamentFormController implements Initializable {

    @FXML private Label titreFormulaire;
    @FXML private TextField champNom;
    @FXML private TextArea champDescription;
    @FXML private ComboBox<Categorie> comboCategorie;
    @FXML private ComboBox<Fournisseur> comboFournisseur;
    @FXML private TextField champPrixAchat;
    @FXML private TextField champPrixVente;
    @FXML private TextField champSeuilMinimal;
    @FXML private TextField champQuantiteInitiale;
    @FXML private DatePicker datePickerFabrication;
    @FXML private DatePicker datePickerExpiration;
    @FXML private ComboBox<String> comboTypeVente;
    @FXML private Label labelErreur;

    private final MedicamentService medicamentService = new MedicamentService();
    private final CategorieService categorieService = new CategorieService();
    private final StockService stockService = new StockService();
    private final FournisseurDAO fournisseurDAO = new FournisseurDAOImp();

    private Medicament medicamentEnCours;
    private Runnable surEnregistrement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture du formulaire : Médicament");
        comboCategorie.getItems().setAll(categorieService.trouverTous());
        comboFournisseur.getItems().setAll(fournisseurDAO.trouverTous());
        comboTypeVente.getItems().setAll("Libre", "Ordonnance");
    }

    public void initialiser(Medicament medicament, Runnable surEnregistrement) {
        this.medicamentEnCours = medicament;
        this.surEnregistrement = surEnregistrement;

        if (medicament != null) {
            titreFormulaire.setText("Modifier le médicament");
            champNom.setText(medicament.getNomMedicament());
            champDescription.setText(medicament.getDescriptionMedicament());
            comboCategorie.setValue(medicament.getCategorieMedicament());
            comboFournisseur.setValue(medicament.getFournisseurMedicament());
            champPrixAchat.setText(String.valueOf(medicament.getPrixDAchatMedicament()));
            champPrixVente.setText(String.valueOf(medicament.getPrixDeVenteMedicament()));
            champSeuilMinimal.setText(String.valueOf(medicament.getSeuilMinimalMedicament()));
            datePickerFabrication.setValue(medicament.getDateDeFabricationMedicament().toLocalDate());
            datePickerExpiration.setValue(medicament.getDateDExpirationMedicament().toLocalDate());
            comboTypeVente.setValue(medicament.getTypeVente());
        }
    }

    @FXML
    private void enregistrer() {
        try {
            Medicament medicament = medicamentEnCours != null ? medicamentEnCours : new Medicament();

            medicament.setNomMedicament(champNom.getText());
            medicament.setDescriptionMedicament(champDescription.getText());
            medicament.setCategorieMedicament(comboCategorie.getValue());
            medicament.setFournisseurMedicament(comboFournisseur.getValue());
            medicament.setPrixDAchatMedicament(Double.parseDouble(champPrixAchat.getText()));
            medicament.setPrixDeVenteMedicament(Double.parseDouble(champPrixVente.getText()));
            medicament.setSeuilMinimalMedicament(Integer.parseInt(champSeuilMinimal.getText()));
            medicament.setDateDeFabricationMedicament(Date.valueOf(datePickerFabrication.getValue()));
            medicament.setDateDExpirationMedicament(Date.valueOf(datePickerExpiration.getValue()));
            medicament.setTypeVente(comboTypeVente.getValue());

            if (medicamentEnCours == null) {
                medicamentService.ajouter(medicament);
                // Crée la ligne correspondante dans STOCK avec la quantité initiale saisie
                stockService.creerStockInitial(medicament, Integer.parseInt(champQuantiteInitiale.getText()));
            } else {
                medicamentService.modifier(medicament);
            }

            surEnregistrement.run(); // rafraîchit le tableau dans MedicamentController
            fermerFenetre();

        } catch (NumberFormatException e) {
            labelErreur.setText("Prix et seuil doivent être des nombres valides.");
        } catch (NullPointerException e) {
            labelErreur.setText("Veuillez renseigner les dates et le type de vente.");
        } catch (Exception e) {
            labelErreur.setText(e.getMessage());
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
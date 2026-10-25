package application.controller;

import application.dao.FournisseurDAOImp;
import application.dao.impl.FournisseurDAO;
import application.model.Categorie;
import application.model.Fournisseur;
import application.model.Medicament;
import application.service.CategorieService;
import application.service.MedicamentService;
import application.service.StockService;
import application.util.ImageStorage;
import application.util.Log;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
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
    @FXML private ImageView apercuImage;
    @FXML private Button boutonRetirerImage;
    @FXML private Label labelImage;
    @FXML private Label labelErreur;

    private final MedicamentService medicamentService = new MedicamentService();
    private final CategorieService categorieService = new CategorieService();
    private final StockService stockService = new StockService();
    private final FournisseurDAO fournisseurDAO = new FournisseurDAOImp();

    private Medicament medicamentEnCours;
    private Runnable surEnregistrement;
    private String imageInitiale;
    private File imageChoisie;
    private boolean imageRetiree;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture du formulaire : Médicament");
        comboCategorie.getItems().setAll(categorieService.trouverTous());
        comboFournisseur.getItems().setAll(fournisseurDAO.trouverTous());
        comboTypeVente.getItems().setAll("Libre", "Ordonnance");
        afficherImage(null);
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
            imageInitiale = medicament.getImage();
            afficherImage(imageInitiale);
        }
    }

    private void afficherImage(String nomFichier) {
        apercuImage.setImage(ImageStorage.charger(nomFichier));
        boolean possedeImage = nomFichier != null && !nomFichier.isBlank();
        boutonRetirerImage.setDisable(!possedeImage);
        labelImage.setText(possedeImage
                ? "Image actuelle : " + nomFichier
                : "PNG, JPG, GIF ou BMP — 5 Mo maximum.");
    }

    @FXML
    private void choisirImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir l'image du médicament");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                new FileChooser.ExtensionFilter("Tous les fichiers", "*.*"));

        File fichier = chooser.showOpenDialog(apercuImage.getScene().getWindow());
        if (fichier == null) {
            return;
        }

        Image apercu = ImageStorage.chargerFichier(fichier);
        if (apercu == null || apercu.isError()) {
            labelErreur.setText("Ce fichier n'est pas une image valide.");
            return;
        }

        imageChoisie = fichier;
        imageRetiree = false;
        apercuImage.setImage(apercu);
        boutonRetirerImage.setDisable(false);
        labelImage.setText(fichier.getName());
        labelErreur.setText("");
    }

    @FXML
    private void retirerImage() {
        imageChoisie = null;
        imageRetiree = true;
        afficherImage(null);
    }

    @FXML
    private void enregistrer() {
        Medicament medicament = medicamentEnCours != null ? medicamentEnCours : new Medicament();
        String imageEnregistree = null;
        boolean enregistrementReussi = false;

        try {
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

            if (imageChoisie != null) {
                imageEnregistree = ImageStorage.enregistrer(imageChoisie);
                medicament.setImage(imageEnregistree);
            } else if (imageRetiree) {
                medicament.setImage(null);
            } else {
                medicament.setImage(imageInitiale);
            }

            if (medicamentEnCours == null) {
                medicamentService.ajouter(medicament);
                enregistrementReussi = true;
                // Crée la ligne correspondante dans STOCK avec la quantité initiale saisie
                stockService.creerStockInitial(medicament, Integer.parseInt(champQuantiteInitiale.getText()));
            } else {
                medicamentService.modifier(medicament);
                enregistrementReussi = true;
            }

            if (imageEnregistree != null || imageRetiree) {
                ImageStorage.supprimer(imageInitiale);
            }

            surEnregistrement.run(); // rafraîchit le tableau dans MedicamentController
            fermerFenetre();

        } catch (NumberFormatException e) {
            nettoyerImageEchouee(imageEnregistree, enregistrementReussi);
            labelErreur.setText("Prix et seuil doivent être des nombres valides.");
        } catch (NullPointerException e) {
            nettoyerImageEchouee(imageEnregistree, enregistrementReussi);
            labelErreur.setText("Veuillez renseigner les dates et le type de vente.");
        } catch (Exception e) {
            nettoyerImageEchouee(imageEnregistree, enregistrementReussi);
            labelErreur.setText(e.getMessage());
        }
    }

    /**
     * En cas d'échec avant l'écriture en base, supprime la nouvelle image et
     * restaure l'image d'origine de l'objet en cours d'édition.
     */
    private void nettoyerImageEchouee(String imageEnregistree, boolean enregistrementReussi) {
        if (enregistrementReussi) {
            return;
        }
        if (imageEnregistree != null) {
            ImageStorage.supprimer(imageEnregistree);
        }
        if (medicamentEnCours != null) {
            medicamentEnCours.setImage(imageInitiale);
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
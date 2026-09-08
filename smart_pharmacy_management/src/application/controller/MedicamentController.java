package application.controller;

import application.model.Medicament;
import application.service.MedicamentService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class MedicamentController implements Initializable {


    @FXML private TextField champRecherche;
    @FXML private Label alerteLabel;
    @FXML private TableView<Medicament> tableMedicaments;
    @FXML private TableColumn<Medicament, String> colNom;
    @FXML private TableColumn<Medicament, String> colCategorie;
    @FXML private TableColumn<Medicament, String> colFournisseur;
    @FXML private TableColumn<Medicament, Number> colPrixAchat;
    @FXML private TableColumn<Medicament, Number> colPrixVente;
    @FXML private TableColumn<Medicament, String> colExpiration;
    @FXML private TableColumn<Medicament, String> colStatut;
    @FXML private TableColumn<Medicament, Void> colActions;

    private final MedicamentService medicamentService = new MedicamentService();
    private final ObservableList<Medicament> donnees = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomMedicament"));
        colPrixAchat.setCellValueFactory(new PropertyValueFactory<>("prixDAchatMedicament"));
        colPrixVente.setCellValueFactory(new PropertyValueFactory<>("prixDeVenteMedicament"));


        colCategorie.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCategorieMedicament() != null
                        ? data.getValue().getCategorieMedicament().getNomCategorie() : ""));

        colFournisseur.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getFournisseurMedicament() != null
                        ? data.getValue().getFournisseurMedicament().getNomEntrepriseFournisseur() : ""));

        colExpiration.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().getDateDExpirationMedicament())));


        colStatut.setCellValueFactory(data -> new SimpleStringProperty(
                medicamentService.niveauExpiration(data.getValue())));

        ajouterColonneActions();
        tableMedicaments.setItems(donnees);
    }

    private void ajouterColonneActions() {
        colActions.setCellFactory(colonne -> new TableCell<Medicament, Void>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnModifier, btnSupprimer);

            {
                btnModifier.setOnAction(e -> ouvrirFormulaire(getTableView().getItems().get(getIndex())));
                btnSupprimer.setOnAction(e -> supprimer(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : conteneur);
            }
        });
    }

    private void chargerDonnees() {
        donnees.setAll(medicamentService.trouverTous());
        mettreAJourAlerte();
    }

    private void mettreAJourAlerte() {
        int nb = medicamentService.trouverExpirationProche().size();
        alerteLabel.setText(nb > 0
                ? nb + " médicament(s) proche(s) de l'expiration (moins de 30 jours)."
                : "Aucune alerte d'expiration pour le moment.");
    }

    @FXML
    private void rechercher() {
        String motCle = champRecherche.getText();
        donnees.setAll(motCle == null || motCle.isBlank()
                ? medicamentService.trouverTous()
                : medicamentService.rechercherParNom(motCle));
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    private void ouvrirFormulaire(Medicament medicamentAModifier) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ressources/com/pharmacy/fxml/medicamentForm.fxml"));
            Parent root = loader.load();

            MedicamentFormController formController = loader.getController();
            formController.initialiser(medicamentAModifier, this::chargerDonnees);

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL); // bloque la fenêtre principale tant que le formulaire est ouvert
            fenetre.setTitle(medicamentAModifier == null ? "Ajouter un médicament" : "Modifier le médicament");
            fenetre.setScene(new Scene(root));
            fenetre.showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur lors de l'ouverture du formulaire : " + e.getMessage()).showAndWait();
        }
    }

    private void supprimer(Medicament medicament) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer définitivement " + medicament.getNomMedicament() + " ?");
        confirmation.showAndWait().filter(reponse -> reponse == ButtonType.OK).ifPresent(reponse -> {
            try {
                medicamentService.supprimer(medicament.getIdMedicament());
                chargerDonnees();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
            }
        });
    }
}
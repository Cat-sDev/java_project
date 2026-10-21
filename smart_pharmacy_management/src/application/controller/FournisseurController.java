package application.controller;

import application.model.Fournisseur;
import application.service.FournisseurService;
import application.util.AlertUtil;
import application.util.SceneUtil;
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
import java.util.Optional;
import java.util.ResourceBundle;

public class FournisseurController implements Initializable {

    @FXML private Button addFournisseurButton;
    @FXML private TextField searchField;
    @FXML private TableView<Fournisseur> fournisseursTable;
    @FXML private TableColumn<Fournisseur, String> colNomEntreprise;
    @FXML private TableColumn<Fournisseur, String> colNomResponsable;
    @FXML private TableColumn<Fournisseur, String> colTelephone;
    @FXML private TableColumn<Fournisseur, String> colAdresse;
    @FXML private TableColumn<Fournisseur, String> colEmail;
    @FXML private TableColumn<Fournisseur, Void> colActions;

    private final FournisseurService fournisseurService = new FournisseurService();
    private final ObservableList<Fournisseur> donnees = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        ajouterColonneActions();
        fournisseursTable.setItems(donnees);
        chargerDonnees();

        addFournisseurButton.setOnAction(e -> ouvrirFormulaire(null));
        searchField.textProperty().addListener((obs, ancien, nouveau) -> rechercher(nouveau));
    }
    private void configurerColonnes() {
        colNomEntreprise.setCellValueFactory(new PropertyValueFactory<>("nomEntrepriseFournisseur"));
        colNomResponsable.setCellValueFactory(new PropertyValueFactory<>("nomResponsableFournisseur"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephoneFournisseur"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresseFournisseur"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("emailFournisseur"));
    }
    private void ajouterColonneActions() {
        colActions.setCellFactory(colonne -> new TableCell<Fournisseur, Void>() {
            private final Button btnModifier = new Button("\uD83D\uDD8B\uFE0F");
            private final Button btnSupprimer = new Button("\uD83D\uDDD1\uFE0F");
            private final HBox conteneur = new HBox(8, btnModifier, btnSupprimer);

            {
                btnModifier.getStyleClass().addAll("btn-secondary", "btn-small");
                btnSupprimer.getStyleClass().addAll("btn-danger", "btn-small");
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
        try {
            donnees.setAll(fournisseurService.trouverTous());
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors du chargement des fournisseurs : " + e.getMessage());
        }
    }
    private void rechercher(String motCle) {
        try {
            donnees.setAll(motCle == null || motCle.isBlank()
                    ? fournisseurService.trouverTous()
                    : fournisseurService.rechercherParNom(motCle));
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de la recherche : " + e.getMessage());
        }
    }


    private void supprimer(Fournisseur fournisseur) {
        boolean confirme = AlertUtil.confirmer(
                "Supprimer le fournisseur \"" + fournisseur.getNomEntrepriseFournisseur() + "\" ?");
        if (confirme) {
            try {
                fournisseurService.supprimer(fournisseur.getIdFournisseur());
                chargerDonnees();
            } catch (Exception e) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }

    private void ouvrirFormulaire(Fournisseur fournisseurAModifier) {
        try {
            String cheminFxml = SceneUtil.BASE_FXML + "fournisseurForm.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();
            SceneUtil.appliquerCss(root, cheminFxml);

            FournisseurFormController formController = loader.getController();
            formController.initialiser(fournisseurAModifier, this::chargerDonnees);

            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.setTitle(fournisseurAModifier == null ? "Ajouter un fournisseur" : "Modifier le fournisseur");
            fenetre.setScene(new Scene(root));
            fenetre.showAndWait();
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de l'ouverture du formulaire : " + e.getMessage());
        }
    }

}
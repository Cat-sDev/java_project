package application.controller;

import application.exception.DAOException;
import application.model.Categorie;
import application.service.CategorieService;
import application.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.ResourceBundle;

public class CategorieController implements Initializable {


    @FXML private TableView<Categorie> tableCategories;
    @FXML private TableColumn<Categorie, String> colNom;
    @FXML private TableColumn<Categorie, Void> colActions;

    private final CategorieService categorieService = new CategorieService();
    private final ObservableList<Categorie> donnees = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomCategorie"));
        ajouterColonneActions();
        tableCategories.setItems(donnees);
        chargerDonnees();
    }

    private void ajouterColonneActions() {
        colActions.setCellFactory(colonne -> new TableCell<Categorie, Void>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnModifier, btnSupprimer);

            {
                btnModifier.getStyleClass().addAll("btn-secondary", "btn-small");
                btnSupprimer.getStyleClass().addAll("btn-danger", "btn-small");
                btnModifier.setOnAction(e -> ouvrirModification(getTableView().getItems().get(getIndex())));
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
        donnees.setAll(categorieService.trouverTous());
    }

    @FXML
    private void ouvrirAjout() {
        AlertUtil.saisieTexte("Ajouter une catégorie", "Nom de la catégorie :", null)
                .ifPresent(nom -> {
                    try {
                        Categorie categorie = new Categorie();
                        categorie.setNomCategorie(nom.trim());
                        categorieService.ajouter(categorie);
                        chargerDonnees();
                    } catch (DAOException e) {
                        afficherErreur(e.getMessage());
                    }
                });
    }

    private void ouvrirModification(Categorie categorie) {
        AlertUtil.saisieTexte("Modifier la catégorie", "Nouveau nom :", categorie.getNomCategorie())
                .ifPresent(nouveauNom -> {
                    try {
                        categorie.setNomCategorie(nouveauNom.trim());
                        categorieService.modifier(categorie);
                        chargerDonnees();
                    } catch (DAOException e) {
                        afficherErreur(e.getMessage());
                    }
                });
    }

    private void supprimer(Categorie categorie) {
        boolean confirme = AlertUtil.confirmer("Supprimer la catégorie \"" + categorie.getNomCategorie() + "\" ?");
            if(confirme){
                try {
                categorieService.supprimer(categorie.getIdCategorie());
                chargerDonnees();
            } catch (DAOException e) {
                afficherErreur(e.getMessage());
            }
        };
    }

    private void afficherErreur(String message) {
        AlertUtil.erreur(message);
    }
}
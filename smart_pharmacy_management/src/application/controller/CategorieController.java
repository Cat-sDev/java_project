package application.controller;

import application.exception.DAOException;
import application.model.Categorie;
import application.service.CategorieService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

public class CategorieController implements Initializable {


    @FXML private TextField champRecherche;
    @FXML private TableView<Categorie> tableCategories;
    @FXML private TableColumn<Categorie, String> colNom;
    @FXML private TableColumn<Categorie, Void> colActions;

    private final CategorieService categorieService = new CategorieService();
    private final ObservableList<Categorie> donnees = FXCollections.observableArrayList();
    private final FilteredList<Categorie> donneesFiltrees = new FilteredList<>(donnees, categorie -> true);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomCategorie"));
        ajouterColonneActions();
        tableCategories.setItems(donneesFiltrees);
        tableCategories.setPlaceholder(new Label("Aucune catégorie ne correspond à la recherche."));
        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> filtrer(nouveau));
        chargerDonnees();
    }

    private void ajouterColonneActions() {
        colActions.setCellFactory(colonne -> new TableCell<Categorie, Void>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnModifier, btnSupprimer);

            {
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

    private void filtrer(String motCle) {
        String filtre = motCle == null ? "" : motCle.trim().toLowerCase();
        donneesFiltrees.setPredicate(categorie -> filtre.isEmpty()
                || (categorie.getNomCategorie() != null
                && categorie.getNomCategorie().toLowerCase().contains(filtre)));
    }

    private void chargerDonnees() {
        donnees.setAll(categorieService.trouverTous());
    }

    @FXML
    private void ouvrirAjout() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Ajouter une catégorie");
        dialog.setHeaderText(null);
        dialog.setContentText("Nom de la catégorie :");

        Optional<String> resultat = dialog.showAndWait();
        resultat.ifPresent(nom -> {
            try {
                Categorie categorie = new Categorie();
                categorie.setNomCategorie(nom);
                categorieService.ajouter(categorie);
                chargerDonnees();
            } catch (DAOException e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void ouvrirModification(Categorie categorie) {
        TextInputDialog dialog = new TextInputDialog(categorie.getNomCategorie());
        dialog.setTitle("Modifier la catégorie");
        dialog.setHeaderText(null);
        dialog.setContentText("Nouveau nom :");

        Optional<String> resultat = dialog.showAndWait();
        resultat.ifPresent(nouveauNom -> {
            try {
                categorie.setNomCategorie(nouveauNom);
                categorieService.modifier(categorie);
                chargerDonnees();
            } catch (DAOException e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void supprimer(Categorie categorie) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer la catégorie \"" + categorie.getNomCategorie() + "\" ?");
        confirmation.showAndWait().filter(reponse -> reponse == ButtonType.OK).ifPresent(reponse -> {
            try {
                categorieService.supprimer(categorie.getIdCategorie());
                chargerDonnees();
            } catch (DAOException e) {
                // Message venant de CategorieDAOImp.supprimer() : intercepte le cas où
                // FK_CLASSE (database.sql) bloque la suppression (médicaments rattachés).
                afficherErreur(e.getMessage());
            }
        });
    }

    private void afficherErreur(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
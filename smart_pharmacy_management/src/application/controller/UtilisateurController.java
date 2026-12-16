package application.controller;

import application.exception.DAOException;
import application.model.Administrateur;
import application.model.Pharmacien;
import application.service.UtilisateurService;

import application.util.AlertUtil;
import application.util.SceneUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class UtilisateurController implements Initializable {

    @FXML private TextField champRecherchePharmaciens;
    @FXML private TableView<Pharmacien> tablePharmaciens;
    @FXML private TableColumn<Pharmacien, String> colNomPharmacien;
    @FXML private TableColumn<Pharmacien, String> colPrenomPharmacien;
    @FXML private TableColumn<Pharmacien, String> colEmailPharmacien;
    @FXML private TableColumn<Pharmacien, String> colStatutPharmacien;
    @FXML private TableColumn<Pharmacien, String> colNumeroOrdre;
    @FXML private TableColumn<Pharmacien, String> colDateEmbauche;
    @FXML private TableColumn<Pharmacien, Void> colActionsPharmacien;

    @FXML private TextField champRechercheAdministrateurs;
    @FXML private TableView<Administrateur> tableAdministrateurs;
    @FXML private TableColumn<Administrateur, String> colNomAdmin;
    @FXML private TableColumn<Administrateur, String> colPrenomAdmin;
    @FXML private TableColumn<Administrateur, String> colEmailAdmin;

    private final UtilisateurService utilisateurService = new UtilisateurService();
    private final ObservableList<Pharmacien> donneesPharmaciens = FXCollections.observableArrayList();
    private final ObservableList<Administrateur> donneesAdministrateurs = FXCollections.observableArrayList();
    private final FilteredList<Pharmacien> pharmaciensFiltres = new FilteredList<>(donneesPharmaciens, p -> true);
    private final FilteredList<Administrateur> administrateursFiltres =
            new FilteredList<>(donneesAdministrateurs, a -> true);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnesPharmaciens();
        configurerColonnesAdministrateurs();
        champRecherchePharmaciens.textProperty().addListener((obs, ancien, nouveau) -> filtrerPharmaciens(nouveau));
        champRechercheAdministrateurs.textProperty().addListener((obs, ancien, nouveau) -> filtrerAdministrateurs(nouveau));
        chargerDonnees();
    }

    private void configurerColonnesPharmaciens() {
        colNomPharmacien.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenomPharmacien.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmailPharmacien.setCellValueFactory(new PropertyValueFactory<>("email"));
        colStatutPharmacien.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().isSuspendu() ? "Suspendu" : "Actif"));
        colStatutPharmacien.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(statut);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + ("Suspendu".equals(statut) ? "#dc2626" : "#16a34a") + ";");
                }
            }
        });
        colNumeroOrdre.setCellValueFactory(new PropertyValueFactory<>("numeroOrdre"));
        colDateEmbauche.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().getDateDEmbauche())));

        colActionsPharmacien.setCellFactory(colonne -> new TableCell<>() {
            private final Button btnModifier = new Button();
            private final Button btnSuspendre = new Button();
            private final SVGPath iconeSuspendre = new SVGPath();
            private final Tooltip infoSuspendre = new Tooltip();
            private final HBox conteneur = new HBox(6, btnModifier, btnSuspendre);
            {
                conteneur.getStyleClass().add("table-actions");

                SVGPath iconeModifier = new SVGPath();
                iconeModifier.setContent("M4 20h4L18 10l-4-4L4 16v4z M14 6l4 4");
                iconeModifier.getStyleClass().add("button-glyph-secondary");
                btnModifier.setGraphic(iconeModifier);
                btnModifier.setTooltip(new Tooltip("Modifier"));
                btnModifier.setAccessibleText("Modifier le pharmacien");
                btnModifier.getStyleClass().addAll("btn-secondary", "btn-small");

                iconeSuspendre.getStyleClass().add("button-glyph-secondary");
                btnSuspendre.setGraphic(iconeSuspendre);
                btnSuspendre.setTooltip(infoSuspendre);
                btnSuspendre.getStyleClass().addAll("btn-secondary", "btn-small");

                btnModifier.setOnAction(e -> ouvrirModificationPharmacien(getTableView().getItems().get(getIndex())));
                btnSuspendre.setOnAction(e -> basculerSuspension(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Pharmacien pharmacien = getTableView().getItems().get(getIndex());
                    boolean suspendu = pharmacien.isSuspendu();
                    iconeSuspendre.setContent(suspendu ? "M8 5l11 7-11 7z" : "M9 5v14 M15 5v14");
                    infoSuspendre.setText(suspendu ? "Réactiver" : "Suspendre");
                    btnSuspendre.setAccessibleText(suspendu ? "Réactiver le pharmacien" : "Suspendre le pharmacien");
                    setGraphic(conteneur);
                }
            }
        });

        tablePharmaciens.setItems(pharmaciensFiltres);
        tablePharmaciens.setPlaceholder(new Label("Aucun pharmacien ne correspond à la recherche."));
    }

    private void filtrerPharmaciens(String motCle) {
        String filtre = normaliser(motCle);
        pharmaciensFiltres.setPredicate(pharmacien -> filtre.isEmpty()
                || contient(pharmacien.getNom(), filtre)
                || contient(pharmacien.getPrenom(), filtre)
                || contient(pharmacien.getEmail(), filtre)
                || contient(pharmacien.getNumeroOrdre(), filtre));
    }

    private void filtrerAdministrateurs(String motCle) {
        String filtre = normaliser(motCle);
        administrateursFiltres.setPredicate(administrateur -> filtre.isEmpty()
                || contient(administrateur.getNom(), filtre)
                || contient(administrateur.getPrenom(), filtre)
                || contient(administrateur.getEmail(), filtre));
    }

    private String normaliser(String motCle) {
        return motCle == null ? "" : motCle.trim().toLowerCase();
    }

    private boolean contient(String valeur, String filtre) {
        return valeur != null && valeur.toLowerCase().contains(filtre);
    }

    private void configurerColonnesAdministrateurs() {
        colNomAdmin.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenomAdmin.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmailAdmin.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableAdministrateurs.setItems(administrateursFiltres);
        tableAdministrateurs.setPlaceholder(new Label("Aucun administrateur ne correspond à la recherche."));
    }

    private void chargerDonnees() {
        try {
            donneesPharmaciens.setAll(utilisateurService.listerPharmaciens());
            donneesAdministrateurs.setAll(utilisateurService.listerAdministrateurs());
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void ouvrirAjoutPharmacien() {
        ouvrirFormulaire(null);
    }

    private void ouvrirModificationPharmacien(Pharmacien pharmacien) {
        ouvrirFormulaire(pharmacien);
    }

    private void ouvrirFormulaire(Pharmacien pharmacienAModifier) {
        try {
            String cheminFxml = SceneUtil.BASE_FXML + "pharmacien_form.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();

            PharmacienFormController formController = loader.getController();
            formController.initialiser(pharmacienAModifier, this::chargerDonnees);

            String titre = pharmacienAModifier == null ? "Ajouter un pharmacien" : "Modifier le pharmacien";
            // Le CSS est appliqué au nœud ET à la scène : une fenêtre ouverte
            // à part n'hérite pas des styles de la fenêtre appelante.
            Stage fenetre = SceneUtil.fenetreModale(root, cheminFxml, titre,
                    tablePharmaciens.getScene().getWindow(), 660, 580);
            fenetre.showAndWait();
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de l'ouverture du formulaire : " + e.getMessage());
        }
    }

    private void basculerSuspension(Pharmacien pharmacien) {
        boolean suspendre = !pharmacien.isSuspendu();
        String action = suspendre ? "Suspendre" : "Réactiver";
        String consequence = suspendre
                ? "Il ne pourra plus se connecter à l'application."
                : "Il pourra de nouveau se connecter.";
        if (!AlertUtil.confirmer(action + " " + pharmacien.getPrenom() + " " + pharmacien.getNom()
                + " ?\n" + consequence)) {
            return;
        }
        try {
            utilisateurService.modifierSuspensionPharmacien(pharmacien.getIdUser(), suspendre);
            chargerDonnees();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

}
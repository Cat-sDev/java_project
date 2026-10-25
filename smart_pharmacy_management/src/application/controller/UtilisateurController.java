package application.controller;

import application.exception.DAOException;
import application.model.Administrateur;
import application.model.JournalEntree;
import application.model.Pharmacien;
import application.service.JournalActiviteService;
import application.service.UtilisateurService;

import application.util.AlertUtil;
import application.util.SceneUtil;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class UtilisateurController implements Initializable {

    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int LIMITE_JOURNAL = 200;

    @FXML private TableView<Pharmacien> tablePharmaciens;
    @FXML private TableColumn<Pharmacien, String> colNomPharmacien;
    @FXML private TableColumn<Pharmacien, String> colPrenomPharmacien;
    @FXML private TableColumn<Pharmacien, String> colEmailPharmacien;
    @FXML private TableColumn<Pharmacien, String> colStatutPharmacien;
    @FXML private TableColumn<Pharmacien, String> colNumeroOrdre;
    @FXML private TableColumn<Pharmacien, String> colDateEmbauche;
    @FXML private TableColumn<Pharmacien, Void> colActionsPharmacien;

    @FXML private TableView<Administrateur> tableAdministrateurs;
    @FXML private TableColumn<Administrateur, String> colNomAdmin;
    @FXML private TableColumn<Administrateur, String> colPrenomAdmin;
    @FXML private TableColumn<Administrateur, String> colEmailAdmin;

    @FXML private TableView<JournalEntree> tableJournal;
    @FXML private TableColumn<JournalEntree, String> colJournalDate;
    @FXML private TableColumn<JournalEntree, String> colJournalAction;
    @FXML private TableColumn<JournalEntree, String> colJournalUtilisateur;

    private final UtilisateurService utilisateurService = new UtilisateurService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();
    private final ObservableList<Pharmacien> donneesPharmaciens = FXCollections.observableArrayList();
    private final ObservableList<Administrateur> donneesAdministrateurs = FXCollections.observableArrayList();
    private final ObservableList<JournalEntree> donneesJournal = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnesPharmaciens();
        configurerColonnesAdministrateurs();
        configurerColonnesJournal();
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
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSuspendre = new Button();
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox conteneur = new HBox(8, btnModifier, btnSuspendre, btnSupprimer);
            {
                btnModifier.getStyleClass().addAll("btn-secondary", "btn-small");
                btnSuspendre.getStyleClass().addAll("btn-secondary", "btn-small");
                btnSupprimer.getStyleClass().addAll("btn-danger", "btn-small");
                btnModifier.setOnAction(e -> ouvrirModificationPharmacien(getTableView().getItems().get(getIndex())));
                btnSuspendre.setOnAction(e -> basculerSuspension(getTableView().getItems().get(getIndex())));
                btnSupprimer.setOnAction(e -> supprimerPharmacien(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Pharmacien pharmacien = getTableView().getItems().get(getIndex());
                    btnSuspendre.setText(pharmacien.isSuspendu() ? "Réactiver" : "Suspendre");
                    setGraphic(conteneur);
                }
            }
        });

        tablePharmaciens.setItems(donneesPharmaciens);
    }

    private void configurerColonnesAdministrateurs() {
        colNomAdmin.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenomAdmin.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmailAdmin.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableAdministrateurs.setItems(donneesAdministrateurs);
    }

    private void configurerColonnesJournal() {
        colJournalDate.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getDateHeure() != null
                        ? data.getValue().getDateHeure().format(FORMAT_DATE_HEURE)
                        : "—"));
        colJournalAction.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAction()));
        colJournalUtilisateur.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getUtilisateur()));
        tableJournal.setItems(donneesJournal);
    }

    private void chargerDonnees() {
        try {
            donneesPharmaciens.setAll(utilisateurService.listerPharmaciens());
            donneesAdministrateurs.setAll(utilisateurService.listerAdministrateurs());
            donneesJournal.setAll(journalActiviteService.lister(LIMITE_JOURNAL));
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
                    tablePharmaciens.getScene().getWindow(), 660, 640);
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

    private void supprimerPharmacien(Pharmacien pharmacien) {
        boolean confirme = AlertUtil.confirmer("Supprimer définitivement " + pharmacien.getPrenom() + " " + pharmacien.getNom() + " ?");
        if (confirme){
            try {
                utilisateurService.supprimerComptePharmacien(pharmacien.getIdUser());
                chargerDonnees();
            } catch (DAOException e) {
                // Ex. "Impossible de supprimer ce pharmacien : il a déjà enregistré des ventes."
                AlertUtil.erreur(e.getMessage());
            }
        };
    }
}
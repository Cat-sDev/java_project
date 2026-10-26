package application.controller;

import application.model.Medicament;
import application.service.MedicamentService;
import application.service.StockService;
import application.util.AlertUtil;
import application.util.ImageStorage;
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
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;

public class MedicamentController implements Initializable {


    @FXML private TextField champRecherche;
    @FXML private ComboBox<String> comboFiltre;
    @FXML private Label alerteLabel;
    @FXML private TableView<Medicament> tableMedicaments;
    @FXML private TableColumn<Medicament, String> colImage;
    @FXML private TableColumn<Medicament, String> colNom;
    @FXML private TableColumn<Medicament, String> colCategorie;
    @FXML private TableColumn<Medicament, String> colFournisseur;
    @FXML private TableColumn<Medicament, Number> colPrixAchat;
    @FXML private TableColumn<Medicament, Number> colPrixVente;
    @FXML private TableColumn<Medicament, String> colExpiration;
    @FXML private TableColumn<Medicament, String> colStatut;
    @FXML private TableColumn<Medicament, Void> colActions;

    private final MedicamentService medicamentService = new MedicamentService();
    private final StockService stockService = new StockService();
    private final ObservableList<Medicament> donnees = FXCollections.observableArrayList();
    private List<Medicament> tousLesMedicaments = new ArrayList<>();
    private String motCle;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        comboFiltre.setItems(FXCollections.observableArrayList(
                "Tous", "Disponibles", "En rupture", "Bientôt expirés", "Expirés"));
        comboFiltre.getSelectionModel().selectFirst();
        comboFiltre.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltre());
        chargerDonnees();
    }

    private void configurerColonnes() {
        colImage.setCellValueFactory(new PropertyValueFactory<>("image"));
        colImage.setCellFactory(colonne -> new TableCell<Medicament, String>() {
            private final ImageView vignette = new ImageView();

            {
                vignette.setFitWidth(42);
                vignette.setFitHeight(42);
                vignette.setPreserveRatio(true);
                vignette.setSmooth(true);
            }

            @Override
            protected void updateItem(String image, boolean empty) {
                super.updateItem(image, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    vignette.setImage(ImageStorage.charger(image));
                    setGraphic(vignette);
                }
            }
        });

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
        colStatut.setCellFactory(colonne -> new TableCell<Medicament, String>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setGraphic(null);
                    return;
                }
                badge.setText(statut);
                badge.getStyleClass().setAll("badge", classeStatut(statut));
                setGraphic(badge);
            }
        });

        ajouterColonneActions();
        tableMedicaments.setItems(donnees);
    }

    private String classeStatut(String statut) {
        return switch (statut) {
            case "Expiré" -> "badge-danger";
            case "Expiration proche" -> "badge-warning";
            default -> "badge-success";
        };
    }

    private void ajouterColonneActions() {
        colActions.setCellFactory(colonne -> new TableCell<Medicament, Void>() {
            private final Button btnModifier = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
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
        tousLesMedicaments = medicamentService.trouverTous();
        appliquerFiltre();
        mettreAJourAlerte();
    }

    // Source de vérité : tousLesMedicaments (chargés une seule fois). Le filtre de la
    // ComboBox puis le mot-clé de recherche ne font qu'y appliquer une rétention.
    private void appliquerFiltre() {
        List<Medicament> resultat = new ArrayList<>(tousLesMedicaments);
        String filtre = comboFiltre.getValue();
        if (filtre != null) {
            switch (filtre) {
                case "Expirés" -> resultat.retainAll(new HashSet<>(medicamentService.trouverExpires()));
                case "Bientôt expirés" -> resultat.retainAll(new HashSet<>(medicamentService.trouverExpirationProcheValide()));
                case "En rupture" -> {
                    Set<Integer> ids = stockService.trouverEnRupture().stream()
                            .map(s -> s.getMedicament().getIdMedicament()).collect(Collectors.toSet());
                    resultat.removeIf(m -> !ids.contains(m.getIdMedicament()));
                }
                case "Disponibles" -> {
                    Set<Integer> ids = stockService.trouverTous().stream()
                            .filter(s -> s.getQuantiteStockDisponible() > 0)
                            .map(s -> s.getMedicament().getIdMedicament()).collect(Collectors.toSet());
                    resultat.removeIf(m -> !ids.contains(m.getIdMedicament()));
                }
            }
        }
        if (motCle != null && !motCle.isBlank()) {
            resultat.removeIf(m -> m.getNomMedicament() == null
                    || !m.getNomMedicament().toLowerCase().contains(motCle.toLowerCase()));
        }
        donnees.setAll(resultat);
    }

    private void mettreAJourAlerte() {
        // « proches de l'expiration » exclut les produits déjà périmés : sinon
        // un même médicament était compté dans les deux totaux.
        int nb = medicamentService.trouverExpirationProcheValide().size();
        int expires = medicamentService.trouverExpires().size();
        if (nb == 0 && expires == 0) {
            alerteLabel.setText("Aucune alerte d'expiration pour le moment.");
        } else if (nb == 0) {
            alerteLabel.setText(expires + " médicament(s) expiré(s) à retirer du stock.");
        } else if (expires == 0) {
            alerteLabel.setText(nb + " médicament(s) proche(s) de l'expiration (moins de 30 jours).");
        } else {
            alerteLabel.setText(expires + " expiré(s), " + nb + " proche(s) de l'expiration.");
        }
    }

    @FXML
    private void rechercher() {
        motCle = champRecherche.getText();
        appliquerFiltre();
        mettreAJourAlerte();
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    private void ouvrirFormulaire(Medicament medicamentAModifier) {
        try {
            String cheminFxml = SceneUtil.BASE_FXML + "medicamentForm.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();
            SceneUtil.appliquerCss(root, cheminFxml);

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
        boolean confirme = AlertUtil.confirmer(
                "Supprimer définitivement " + medicament.getNomMedicament() + " ?");
        if (confirme) {
            try {
                medicamentService.supprimer(medicament.getIdMedicament());
                ImageStorage.supprimer(medicament.getImage());
                chargerDonnees();
            } catch (Exception e) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }
}
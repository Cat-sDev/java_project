package application.controller;

import application.exception.DAOException;
import application.model.Medicament;
import application.model.Ordonnance;
import application.model.Reservation;
import application.model.Stock;
import application.service.MedicamentService;
import application.service.OrdonnanceService;
import application.service.ReservationService;
import application.service.StockService;
import application.service.SuiviDemandes;
import application.service.SuiviOrdonnances;
import application.util.AlertUtil;
import application.util.FichierUtil;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;
import javafx.util.converter.IntegerStringConverter;

import java.net.URL;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class OrdonnancePharmacienController implements Initializable {

    @FXML private Label labelResume;
    @FXML private TableView<Ordonnance> tableOrdonnances;
    @FXML private TableColumn<Ordonnance, String> colOrdDate;
    @FXML private TableColumn<Ordonnance, String> colOrdClient;
    @FXML private TableColumn<Ordonnance, String> colOrdFichier;
    @FXML private TableColumn<Ordonnance, String> colOrdTaille;
    @FXML private Button boutonVoir;
    @FXML private Button boutonRefuser;

    @FXML private Label labelSelection;
    @FXML private TextField champRechercheMedicament;
    @FXML private TableView<LignePreparation> tablePreparation;
    @FXML private TableColumn<LignePreparation, String> colPrepMedicament;
    @FXML private TableColumn<LignePreparation, Number> colPrepStock;
    @FXML private TableColumn<LignePreparation, Number> colPrepPrix;
    @FXML private TableColumn<LignePreparation, Integer> colPrepQuantite;
    @FXML private TableColumn<LignePreparation, Number> colPrepSousTotal;
    @FXML private TableColumn<LignePreparation, Void> colPrepSupprimer;
    @FXML private Label labelTotal;
    @FXML private Button boutonCreerReservation;

    private final OrdonnanceService ordonnanceService = new OrdonnanceService();
    private final ReservationService reservationService = new ReservationService();
    private final MedicamentService medicamentService = new MedicamentService();
    private final StockService stockService = new StockService();

    private final ObservableList<Ordonnance> ordonnances = FXCollections.observableArrayList();
    private final ObservableList<LignePreparation> preparation = FXCollections.observableArrayList();
    private final Timeline rafraichissementAutomatique =
            new Timeline(new KeyFrame(Duration.seconds(30), e -> charger(true)));

    private boolean rechargement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerTableOrdonnances();
        configurerTablePreparation();

        tableOrdonnances.setItems(ordonnances);
        tablePreparation.setItems(preparation);
        tableOrdonnances.setPlaceholder(new Label("Aucune ordonnance en attente."));
        tablePreparation.setPlaceholder(new Label(
                "Ajoutez des médicaments pour préparer la réservation."));

        tableOrdonnances.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancienne, nouvelle) -> changerSelection(ancienne, nouvelle));

        // Réservation possible uniquement avec une ordonnance sélectionnée et des médicaments.
        boutonCreerReservation.disableProperty().bind(
                Bindings.isNull(tableOrdonnances.getSelectionModel().selectedItemProperty())
                        .or(Bindings.isEmpty(preparation)));

        rafraichissementAutomatique.setCycleCount(Timeline.INDEFINITE);
        tableOrdonnances.sceneProperty().addListener((obs, ancienne, nouvelle) -> {
            if (nouvelle == null) {
                rafraichissementAutomatique.stop();
            } else {
                rafraichissementAutomatique.play();
            }
        });

        charger(false);
    }

    @FXML
    private void actualiser() {
        charger(false);
    }

    private void configurerTableOrdonnances() {
        colOrdDate.setCellValueFactory(data -> new SimpleStringProperty(
                formaterDate(data.getValue().getDateUpload())));
        colOrdClient.setCellValueFactory(data -> new SimpleStringProperty(
                nomClient(data.getValue())));
        colOrdFichier.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getNomOriginal()));
        colOrdTaille.setCellValueFactory(data -> new SimpleStringProperty(
                formaterTaille(data.getValue().getTaille())));
    }

    private void configurerTablePreparation() {
        colPrepMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament().getNomMedicament()));
        colPrepStock.setCellValueFactory(data -> new SimpleIntegerProperty(
                data.getValue().getStockDisponible()));
        colPrepPrix.setCellValueFactory(data -> new SimpleDoubleProperty(
                data.getValue().getPrixUnitaire()));
        colPrepSousTotal.setCellValueFactory(data -> data.getValue().sousTotalProperty());
        colPrepQuantite.setCellValueFactory(data ->
                data.getValue().quantiteProperty().asObject());

        colPrepPrix.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Number prix, boolean vide) {
                super.updateItem(prix, vide);
                setText(vide || prix == null
                        ? null : String.format(Locale.FRENCH, "%,.0f FCFA", prix.doubleValue()));
            }
        });
        colPrepSousTotal.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Number total, boolean vide) {
                super.updateItem(total, vide);
                setText(vide || total == null
                        ? null : String.format(Locale.FRENCH, "%,.0f FCFA", total.doubleValue()));
            }
        });

        colPrepQuantite.setCellFactory(
                TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colPrepQuantite.setOnEditCommit(evenement -> {
            LignePreparation ligne = evenement.getRowValue();
            Integer nouvelleQuantite = evenement.getNewValue();

            if (nouvelleQuantite == null || nouvelleQuantite <= 0) {
                AlertUtil.avertissement("La quantité doit être supérieure à 0. "
                        + "Pour retirer la ligne, utilisez la corbeille.");
                tablePreparation.refresh();
                return;
            }
            if (nouvelleQuantite > ligne.getQuantiteMax()) {
                AlertUtil.avertissement("Quantité maximale pour cette ligne : "
                        + ligne.getQuantiteMax() + ".");
                tablePreparation.refresh();
                return;
            }
            ligne.setQuantite(nouvelleQuantite);
            recalculerTotal();
        });

        colPrepSupprimer.setCellFactory(colonne -> new TableCell<>() {
            private final Button bouton = new Button();
            {
                SVGPath icone = new SVGPath();
                icone.setContent("M4 7h16 M9 7V5h6v2 M7 7l1 13h8l1-13 M10 11v5 M14 11v5");
                icone.getStyleClass().add("button-glyph-danger");
                bouton.setGraphic(icone);
                bouton.setTooltip(new javafx.scene.control.Tooltip("Retirer du panier"));
                bouton.getStyleClass().addAll("btn-danger", "btn-small");
                bouton.setOnAction(e -> {
                    if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        preparation.remove(getTableView().getItems().get(getIndex()));
                        recalculerTotal();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean vide) {
                super.updateItem(item, vide);
                setGraphic(vide ? null : bouton);
            }
        });
    }

    private void changerSelection(Ordonnance ancienne, Ordonnance nouvelle) {
        if (rechargement) return;

        if (!preparation.isEmpty() && ancienne != null
                && (nouvelle == null || !nouvelle.getIdOrdonnance()
                        .equals(ancienne.getIdOrdonnance()))) {
            if (!AlertUtil.confirmer("Abandonner la préparation de l'ordonnance "
                    + ancienne.getNumero() + " ?")) {
                rechargement = true;
                tableOrdonnances.getSelectionModel().select(ancienne);
                rechargement = false;
                return;
            }
        }

        preparation.clear();
        recalculerTotal();
        mettreAJourEnteteSelection(nouvelle);
    }

    private void afficherSelection(Ordonnance ordonnance) {
        preparation.clear();
        recalculerTotal();
        mettreAJourEnteteSelection(ordonnance);
    }

    private void mettreAJourEnteteSelection(Ordonnance ordonnance) {
        boolean aucune = ordonnance == null;
        boutonVoir.setDisable(aucune);
        boutonRefuser.setDisable(aucune);
        labelSelection.setText(aucune
                ? "Sélectionnez une ordonnance pour préparer la réservation."
                : "Préparation de " + ordonnance.getNumero() + " — " + nomClient(ordonnance));
    }

    private void charger(boolean silencieux) {
        Ordonnance ancienne = tableOrdonnances.getSelectionModel().getSelectedItem();
        Integer idSelection = ancienne == null ? null : ancienne.getIdOrdonnance();

        try {
            List<Ordonnance> nouvelles = ordonnanceService.trouverEnAttenteSansReservation();
            rechargement = true;
            ordonnances.setAll(nouvelles);

            Ordonnance selection = idSelection == null ? null
                    : nouvelles.stream()
                            .filter(ordonnance -> idSelection.equals(ordonnance.getIdOrdonnance()))
                            .findFirst()
                            .orElse(null);

            if (selection == null) {
                tableOrdonnances.getSelectionModel().clearSelection();
            } else {
                tableOrdonnances.getSelectionModel().select(selection);
            }
            rechargement = false;

            labelResume.setText(nouvelles.size() == 1
                    ? "1 ordonnance à traiter"
                    : nouvelles.size() + " ordonnances à traiter");

            if (selection == null) {
                if (ancienne != null) {
                    afficherSelection(null);
                }
            } else if (ancienne != null && idSelection.equals(selection.getIdOrdonnance())) {
                mettreAJourEnteteSelection(selection);
            } else {
                afficherSelection(selection);
            }
        } catch (DAOException e) {
            rechargement = false;
            if (!silencieux) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }

    @FXML
    private void ajouterMedicament() {
        String recherche = champRechercheMedicament.getText();
        if (recherche == null || recherche.isBlank()) return;

        List<Medicament> resultats = medicamentService.rechercherParNom(recherche);
        if (resultats.isEmpty()) {
            AlertUtil.avertissement("Aucun médicament trouvé.");
            return;
        }
        Medicament medicament = resultats.get(0);

        if (medicamentService.estExpire(medicament)) {
            AlertUtil.avertissement("Ce médicament est expiré et ne peut pas être réservé.");
            return;
        }

        Stock stock = stockService.trouverParMedicament(medicament.getIdMedicament());
        int disponible = stock != null ? stock.getQuantiteStockDisponible() : 0;
        if (disponible <= 0) {
            AlertUtil.avertissement("Ce médicament est en rupture de stock.");
            return;
        }

        for (LignePreparation ligne : preparation) {
            if (ligne.getMedicament().getIdMedicament().equals(medicament.getIdMedicament())) {
                if (ligne.getQuantite() + 1 > ligne.getQuantiteMax()) {
                    AlertUtil.avertissement("Stock disponible insuffisant.");
                    return;
                }
                ligne.setQuantite(ligne.getQuantite() + 1);
                recalculerTotal();
                champRechercheMedicament.clear();
                return;
            }
        }

        preparation.add(new LignePreparation(medicament, disponible, 1));
        recalculerTotal();
        champRechercheMedicament.clear();
    }

    @FXML
    private void creerReservation() {
        Ordonnance selection = tableOrdonnances.getSelectionModel().getSelectedItem();
        if (selection == null) {
            AlertUtil.avertissement("Sélectionnez d'abord une ordonnance.");
            return;
        }
        if (preparation.isEmpty()) {
            AlertUtil.avertissement("Ajoutez au moins un médicament.");
            return;
        }
        if (!AlertUtil.confirmer("Créer la réservation de "
                + preparation.size() + " médicament(s) pour "
                + nomClient(selection) + " ?")) {
            return;
        }

        try {
            List<Reservation> lignes = new ArrayList<>();
            for (LignePreparation ligne : preparation) {
                lignes.add(ligne.versReservation());
            }

            reservationService.creerDepuisOrdonnance(selection.getIdOrdonnance(), lignes);
            AlertUtil.succes("Réservation créée pour " + nomClient(selection) + ".");
            preparation.clear();
            recalculerTotal();
            charger(false);
            SuiviDemandes.rafraichir();
            SuiviOrdonnances.rafraichir();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void voirOrdonnance() {
        Ordonnance selection = tableOrdonnances.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        try {
            Ordonnance ordonnance = ordonnanceService.trouverParId(selection.getIdOrdonnance());
            Path fichier = ordonnanceService.creerFichierTemporaire(ordonnance);
            FichierUtil.ouvrir(fichier);
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void refuserOrdonnance() {
        Ordonnance selection = tableOrdonnances.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        if (!AlertUtil.confirmer("Refuser l'ordonnance " + selection.getNumero()
                + " de " + nomClient(selection) + " ?\nLe client en sera informé.")) {
            return;
        }

        try {
            ordonnanceService.refuser(selection.getIdOrdonnance());
            preparation.clear();
            recalculerTotal();
            charger(false);
            SuiviOrdonnances.rafraichir();
            AlertUtil.avertissement("Ordonnance refusée.");
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void recalculerTotal() {
        double total = preparation.stream().mapToDouble(LignePreparation::getSousTotal).sum();
        labelTotal.setText(String.format(Locale.FRENCH, "%,.0f FCFA", total));
    }

    private String nomClient(Ordonnance ordonnance) {
        if (ordonnance.getClient() != null) {
            return ordonnance.getClient().getPrenom() + " " + ordonnance.getClient().getNom();
        }
        return ordonnance.getIdClient() == null
                ? "Client inconnu" : "Client #" + ordonnance.getIdClient();
    }

    private String formaterDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
    }

    private String formaterTaille(long taille) {
        if (taille < 1024) return taille + " o";
        if (taille < 1024 * 1024) {
            return String.format(Locale.FRENCH, "%.1f Ko", taille / 1024.0);
        }
        return String.format(Locale.FRENCH, "%.1f Mo", taille / (1024.0 * 1024.0));
    }

    private static final class LignePreparation {
        private final Medicament medicament;
        private final int stockDisponible;
        private final double prixUnitaire;
        private final SimpleIntegerProperty quantite;
        private final SimpleDoubleProperty sousTotal;

        private LignePreparation(Medicament medicament, int stockDisponible, int quantiteInitiale) {
            this.medicament = medicament;
            this.stockDisponible = stockDisponible;
            this.prixUnitaire = medicament.getPrixDeVenteMedicament();
            this.quantite = new SimpleIntegerProperty(quantiteInitiale);
            this.sousTotal = new SimpleDoubleProperty(quantiteInitiale * prixUnitaire);
        }

        public Medicament getMedicament() { return medicament; }
        public int getStockDisponible() { return stockDisponible; }
        public double getPrixUnitaire() { return prixUnitaire; }
        public int getQuantiteMax() { return stockDisponible; }
        public int getQuantite() { return quantite.get(); }

        public void setQuantite(int nouvelleQuantite) {
            quantite.set(nouvelleQuantite);
            sousTotal.set(nouvelleQuantite * prixUnitaire);
        }

        public SimpleIntegerProperty quantiteProperty() { return quantite; }
        public double getSousTotal() { return sousTotal.get(); }
        public SimpleDoubleProperty sousTotalProperty() { return sousTotal; }

        private Reservation versReservation() {
            return new Reservation(medicament, null, quantite.get());
        }
    }
}

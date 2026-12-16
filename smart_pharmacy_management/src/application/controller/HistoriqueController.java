package application.controller;

import application.exception.DAOException;
import application.model.DetailVente;
import application.model.Reservation;
import application.model.Vente;
import application.service.ReservationService;
import application.service.VenteService;
import application.util.AlertUtil;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ResourceBundle;

public class HistoriqueController implements Initializable {

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";

    // Onglet "Mes demandes"
    @FXML private TextField champRechercheDemandes;
    @FXML private TableView<Reservation> tableDemandes;
    @FXML private TableColumn<Reservation, String> colDemandeMedicament;
    @FXML private TableColumn<Reservation, Number> colDemandeQuantite;
    @FXML private TableColumn<Reservation, String> colDemandeDate;
    @FXML private TableColumn<Reservation, String> colDemandeStatut;

    // Onglet "Mes achats"
    @FXML private TextField champRechercheAchats;
    @FXML private TableView<Vente> tableAchats;
    @FXML private TableColumn<Vente, String> colAchatDate;
    @FXML private TableColumn<Vente, String> colAchatMontant;
    @FXML private Label labelDetail;
    @FXML private TableView<DetailVente> tableLignes;
    @FXML private TableColumn<DetailVente, String> colLigneMedicament;
    @FXML private TableColumn<DetailVente, Number> colLigneQuantite;
    @FXML private TableColumn<DetailVente, String> colLignePrix;
    @FXML private TableColumn<DetailVente, String> colLigneMontant;

    private final ReservationService reservationService = new ReservationService();
    private final VenteService venteService = new VenteService();

    private final ObservableList<Reservation> demandes = FXCollections.observableArrayList();
    private final ObservableList<Vente> achats = FXCollections.observableArrayList();
    private final ObservableList<DetailVente> lignes = FXCollections.observableArrayList();
    private final FilteredList<Reservation> demandesFiltrees = new FilteredList<>(demandes, d -> true);
    private final FilteredList<Vente> achatsFiltres = new FilteredList<>(achats, vente -> true);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerTableDemandes();
        configurerTableAchats();
        configurerTableLignes();
        champRechercheDemandes.textProperty().addListener((obs, ancien, nouveau) -> filtrerDemandes(nouveau));
        champRechercheAchats.textProperty().addListener((obs, ancien, nouveau) -> filtrerAchats(nouveau));
        chargerTout();
    }

    // ---------- Configuration des tableaux ----------

    private void configurerTableDemandes() {
        colDemandeMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament() != null
                        ? data.getValue().getMedicament().getNomMedicament() : ""));
        colDemandeQuantite.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getQuantite()));
        colDemandeDate.setCellValueFactory(data ->
                new SimpleStringProperty(formaterDate(data.getValue().getDateReservation())));
        colDemandeStatut.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatut()));

        colDemandeStatut.setCellFactory(col -> new TableCell<Reservation, String>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(statut);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + couleurStatut(statut) + ";");
                }
            }
        });

        tableDemandes.setItems(demandesFiltrees);
        tableDemandes.setPlaceholder(new Label("Aucune demande pour le moment."));
    }

    private void configurerTableAchats() {
        colAchatDate.setCellValueFactory(data ->
                new SimpleStringProperty(formaterDate(data.getValue().getDateVente())));
        colAchatMontant.setCellValueFactory(data ->
                new SimpleStringProperty(formaterMontant(data.getValue().getMontantTotalVente())));

        tableAchats.setItems(achatsFiltres);
        tableAchats.setPlaceholder(new Label("Aucun achat pour le moment."));

        // Le détail se charge à la sélection, pas d'avance pour toutes les ventes.
        tableAchats.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancien, vente) -> afficherLignes(vente));
    }

    private void configurerTableLignes() {
        colLigneMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament() != null
                        ? data.getValue().getMedicament().getNomMedicament() : ""));
        colLigneQuantite.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getQuantiteDetailVente()));
        colLignePrix.setCellValueFactory(data ->
                new SimpleStringProperty(formaterMontant(data.getValue().getPrixUnitaire())));
        colLigneMontant.setCellValueFactory(data ->
                new SimpleStringProperty(formaterMontant(data.getValue().getMontantDetailVente())));

        tableLignes.setItems(lignes);
        tableLignes.setPlaceholder(new Label(""));
    }

    private void filtrerDemandes(String motCle) {
        String filtre = normaliser(motCle);
        demandesFiltrees.setPredicate(demande -> filtre.isEmpty()
                || contient(demande.getMedicament() == null ? "" : demande.getMedicament().getNomMedicament(), filtre)
                || contient(demande.getStatut(), filtre)
                || contient(formaterDate(demande.getDateReservation()), filtre));
    }

    private void filtrerAchats(String motCle) {
        String filtre = normaliser(motCle);
        achatsFiltres.setPredicate(vente -> filtre.isEmpty()
                || contient(formaterDate(vente.getDateVente()), filtre)
                || contient(formaterMontant(vente.getMontantTotalVente()), filtre));
    }

    private String normaliser(String motCle) {
        return motCle == null ? "" : motCle.trim().toLowerCase();
    }

    private boolean contient(String valeur, String filtre) {
        return valeur != null && valeur.toLowerCase().contains(filtre);
    }

    // ---------- Chargement ----------

    @FXML
    private void actualiser() {
        chargerTout();
    }

    private void chargerTout() {
        try {
            demandes.setAll(reservationService.trouverMesDemandes());
            achats.setAll(venteService.trouverMesAchats());
            afficherLignes(null); // la sélection n'a plus de sens après un rechargement
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void afficherLignes(Vente vente) {
        if (vente == null) {
            lignes.clear();
            labelDetail.setText("Sélectionnez un achat pour voir son détail.");
            return;
        }
        try {
            lignes.setAll(venteService.trouverLignes(vente.getIdVente()));
            labelDetail.setText("Détail de l'achat du " + formaterDate(vente.getDateVente()));
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }



    // ---------- Formatage ----------

    private String formaterDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat(FORMAT_DATE).format(date);
    }

    private String formaterMontant(double montant) {
        return String.format("%,.0f FCFA", montant);
    }

    private String couleurStatut(String statut) {
        return switch (statut) {
            case Reservation.STATUT_CONFIRMEE -> "#16a34a";
            case Reservation.STATUT_VENDUE -> "#2563eb";
            case Reservation.STATUT_REFUSEE -> "#dc2626";
            default -> "#d97706"; // En attente
        };
    }
}
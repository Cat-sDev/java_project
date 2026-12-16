package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.model.DetailVente;
import application.model.JournalEntree;
import application.model.Vente;
import application.service.JournalActiviteService;
import application.service.VenteService;
import application.util.AccessControl;
import application.util.AlertUtil;
import application.util.Log;
import application.util.Permission;
import application.util.SessionManager;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.ResourceBundle;

public class ClientHistoriqueController implements Initializable {

    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int LIMITE_JOURNAL = 200;

    @FXML private Label titre;
    @FXML private TabPane tabPaneActivite;
    @FXML private Tab ongletJournal;
    @FXML private TableView<Vente> tableAchats;
    @FXML private TableColumn<Vente, String> colNumero;
    @FXML private TableColumn<Vente, String> colDate;
    @FXML private TableColumn<Vente, String> colMontant;
    @FXML private TableColumn<Vente, String> colPharmacien;
    @FXML private Label labelDetail;
    @FXML private TableView<DetailVente> tableLignes;
    @FXML private TableColumn<DetailVente, String> colLigneMedicament;
    @FXML private TableColumn<DetailVente, Number> colLigneQuantite;
    @FXML private TableColumn<DetailVente, String> colLignePrix;
    @FXML private TableColumn<DetailVente, String> colLigneMontant;
    @FXML private TableView<JournalEntree> tableJournalClient;
    @FXML private TableColumn<JournalEntree, String> colJournalDate;
    @FXML private TableColumn<JournalEntree, String> colJournalAction;
    @FXML private TextField champRechercheAchats;
    @FXML private TextField champRechercheJournal;

    private final VenteService venteService = new VenteService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();
    private final ObservableList<Vente> achats = FXCollections.observableArrayList();
    private final ObservableList<DetailVente> lignes = FXCollections.observableArrayList();
    private final ObservableList<JournalEntree> activites = FXCollections.observableArrayList();
    private FilteredList<Vente> achatsFiltres;
    private FilteredList<JournalEntree> activitesFiltrees;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture de la fenêtre : Activité du client");
        colNumero.setCellValueFactory(d -> new SimpleStringProperty(numero(d.getValue())));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(formaterDate(d.getValue().getDateVente())));
        colMontant.setCellValueFactory(d -> new SimpleStringProperty(formaterMontant(d.getValue().getMontantTotalVente())));
        colPharmacien.setCellValueFactory(d -> new SimpleStringProperty(nomPharmacien(d.getValue())));
        achatsFiltres = new FilteredList<>(achats, vente -> true);
        tableAchats.setItems(achatsFiltres);
        tableAchats.setPlaceholder(new Label("Aucun achat pour ce client."));
        champRechercheAchats.textProperty().addListener((obs, ancien, valeur) -> filtrerAchats(valeur));
        // Le détail se charge à la sélection, pas d'avance pour toutes les ventes.
        tableAchats.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancien, vente) -> afficherLignes(vente));

        colLigneMedicament.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMedicament() != null ? d.getValue().getMedicament().getNomMedicament() : ""));
        colLigneQuantite.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantiteDetailVente()));
        colLignePrix.setCellValueFactory(d -> new SimpleStringProperty(formaterMontant(d.getValue().getPrixUnitaire())));
        colLigneMontant.setCellValueFactory(d -> new SimpleStringProperty(formaterMontant(d.getValue().getMontantDetailVente())));
        tableLignes.setItems(lignes);

        colJournalDate.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getDateHeure() != null ? d.getValue().getDateHeure().format(FORMAT_DATE_HEURE) : "—"));
        colJournalAction.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAction()));
        activitesFiltrees = new FilteredList<>(activites, entree -> true);
        tableJournalClient.setItems(activitesFiltrees);
        tableJournalClient.setPlaceholder(new Label("Aucune activité enregistrée pour ce client."));
        champRechercheJournal.textProperty().addListener((obs, ancien, valeur) -> filtrerJournal(valeur));
    }

    // Appelée par ClientController juste après le chargement du FXML.
    public void initialiser(Client client) {
        titre.setText("Activité de " + client.getPrenom() + " " + client.getNom());
        try {
            achats.setAll(venteService.trouverAchatsDuClient(client)); // exige GERER_CLIENTS
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }

        boolean peutVoirJournal = AccessControl.possede(
                SessionManager.getUtilisateurConnecte(), Permission.SUPERVISER_SYSTEME);
        if (peutVoirJournal) {
            try {
                activites.setAll(journalActiviteService.listerParUtilisateur(
                        client.getIdUser(), LIMITE_JOURNAL));
            } catch (DAOException e) {
                AlertUtil.erreur(e.getMessage());
            }
        } else {
            tabPaneActivite.getTabs().remove(ongletJournal);
        }
    }

    private void filtrerAchats(String recherche) {
        String terme = recherche == null ? "" : recherche.trim().toLowerCase();
        achatsFiltres.setPredicate(vente -> terme.isEmpty()
                || numero(vente).toLowerCase().contains(terme)
                || formaterDate(vente.getDateVente()).toLowerCase().contains(terme)
                || nomPharmacien(vente).toLowerCase().contains(terme));
    }

    private void filtrerJournal(String recherche) {
        String terme = recherche == null ? "" : recherche.trim().toLowerCase();
        activitesFiltrees.setPredicate(entree -> terme.isEmpty()
                || (entree.getAction() != null && entree.getAction().toLowerCase().contains(terme))
                || (entree.getDateHeure() != null
                        && entree.getDateHeure().format(FORMAT_DATE_HEURE).toLowerCase().contains(terme)));
    }

    private String nomPharmacien(Vente vente) {
        return vente.getPharmacien() != null
                ? vente.getPharmacien().getPrenom() + " " + vente.getPharmacien().getNom()
                : "-";
    }

    private void afficherLignes(Vente vente) {
        if (vente == null) {
            lignes.clear();
            labelDetail.setText("Sélectionnez un achat pour voir son détail.");
            return;
        }
        try {
            lignes.setAll(venteService.trouverLignes(vente.getIdVente()));
            labelDetail.setText("Détail de la vente " + numero(vente));
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    // Même format que l'écran Vente : VT-{année}-{id sur 4 chiffres}.
    private String numero(Vente vente) {
        String annee = vente.getDateVente() == null ? "----"
                : new SimpleDateFormat("yyyy").format(vente.getDateVente());
        return "VT-" + annee + "-" + String.format("%04d", vente.getIdVente());
    }

    private String formaterDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
    }

    private String formaterMontant(double montant) {
        return String.format("%,.0f FCFA", montant);
    }
}
package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.model.DetailVente;
import application.model.Vente;
import application.service.VenteService;
import application.util.AlertUtil;
import application.util.Log;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ResourceBundle;

public class ClientHistoriqueController implements Initializable {

    @FXML private Label titre;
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

    private final VenteService venteService = new VenteService();
    private final ObservableList<Vente> achats = FXCollections.observableArrayList();
    private final ObservableList<DetailVente> lignes = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        Log.page("Ouverture de la fenêtre : Historique d'achats du client");
        colNumero.setCellValueFactory(d -> new SimpleStringProperty(numero(d.getValue())));
        colDate.setCellValueFactory(d -> new SimpleStringProperty(formaterDate(d.getValue().getDateVente())));
        colMontant.setCellValueFactory(d -> new SimpleStringProperty(formaterMontant(d.getValue().getMontantTotalVente())));
        colPharmacien.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getPharmacien() != null
                        ? d.getValue().getPharmacien().getPrenom() + " " + d.getValue().getPharmacien().getNom()
                        : "-"));
        tableAchats.setItems(achats);
        tableAchats.setPlaceholder(new Label("Aucun achat pour ce client."));
        // Le détail se charge à la sélection, pas d'avance pour toutes les ventes.
        tableAchats.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancien, vente) -> afficherLignes(vente));

        colLigneMedicament.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getMedicament() != null ? d.getValue().getMedicament().getNomMedicament() : ""));
        colLigneQuantite.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantiteDetailVente()));
        colLignePrix.setCellValueFactory(d -> new SimpleStringProperty(formaterMontant(d.getValue().getPrixUnitaire())));
        colLigneMontant.setCellValueFactory(d -> new SimpleStringProperty(formaterMontant(d.getValue().getMontantDetailVente())));
        tableLignes.setItems(lignes);
    }

    // Appelée par ClientController juste après le chargement du FXML.
    public void initialiser(Client client) {
        titre.setText("Historique d'achats : " + client.getPrenom() + " " + client.getNom());
        try {
            achats.setAll(venteService.trouverAchatsDuClient(client)); // exige GERER_CLIENTS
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
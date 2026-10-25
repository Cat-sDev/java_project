package application.controller;

import application.exception.DAOException;
import application.model.DetailVente;
import application.model.Vente;
import application.service.VenteService;
import application.util.AlertUtil;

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

public class AchatsController implements Initializable {

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";
    private static final String MESSAGE_DETAIL = "Sélectionnez un achat pour voir son détail.";

    @FXML private TableView<Vente> tableAchats;
    @FXML private TableColumn<Vente, String> colAchatDate;
    @FXML private TableColumn<Vente, String> colAchatMontant;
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
        colAchatDate.setCellValueFactory(data -> new SimpleStringProperty(formaterDate(data.getValue().getDateVente())));
        colAchatMontant.setCellValueFactory(data -> new SimpleStringProperty(formaterMontant(data.getValue().getMontantTotalVente())));
        tableAchats.setItems(achats);
        tableAchats.setPlaceholder(new Label("Aucun achat pour le moment."));
        // Le détail est chargé à la sélection, pas d'avance pour toutes les ventes.
        tableAchats.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancien, vente) -> afficherLignes(vente));

        colLigneMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament() != null
                        ? data.getValue().getMedicament().getNomMedicament() : ""));
        colLigneQuantite.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getQuantiteDetailVente()));
        colLignePrix.setCellValueFactory(data -> new SimpleStringProperty(formaterMontant(data.getValue().getPrixUnitaire())));
        colLigneMontant.setCellValueFactory(data -> new SimpleStringProperty(formaterMontant(data.getValue().getMontantDetailVente())));
        tableLignes.setItems(lignes);
        tableLignes.setPlaceholder(new Label(""));

        charger();
    }

    @FXML
    private void actualiser() {
        charger();
    }

    private void charger() {
        try {
            achats.setAll(venteService.trouverMesAchats());
            afficherLignes(null); // la sélection n'a plus de sens après un rechargement
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void afficherLignes(Vente vente) {
        if (vente == null) {
            lignes.clear();
            labelDetail.setText(MESSAGE_DETAIL);
            return;
        }
        try {
            lignes.setAll(venteService.trouverLignes(vente.getIdVente()));
            labelDetail.setText("Détail de l'achat du " + formaterDate(vente.getDateVente()));
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private String formaterDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat(FORMAT_DATE).format(date);
    }

    private String formaterMontant(double montant) {
        return String.format("%,.0f FCFA", montant);
    }
}
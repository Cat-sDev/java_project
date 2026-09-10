package application.controller;

import application.model.Mouvement;
import application.model.Stock;
import application.service.StockService;
import application.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class StockController implements Initializable {

    @FXML private Label alertLabel;
    @FXML private TableView<Stock> stockTable;
    @FXML private TableColumn<Stock, String> colMedicament;
    @FXML private TableColumn<Stock, String> colType;
    @FXML private TableColumn<Stock, Number> colQuantite;
    @FXML private TableColumn<Stock, String> colDate;
    @FXML private TableColumn<Stock, String> colStatut;

    private final StockService stockService = new StockService();
    private final ObservableList<Stock> donnees = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        chargerDonnees();
    }

    private void configurerColonnes() {
        colMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament().getNomMedicament()));

        colType.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament().getTypeVente()));

        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantiteStockDisponible"));

        colDate.setCellValueFactory(data -> new SimpleStringProperty(dernierMouvement(data.getValue())));

        colStatut.setCellValueFactory(data -> new SimpleStringProperty(
                stockService.niveauStock(data.getValue())));

        stockTable.setItems(donnees);
    }

    // Coût N+1 assumé, sur le même compromis que StockDAOImp (charge le médicament par ligne).
    private String dernierMouvement(Stock stock) {
        List<Mouvement> historique = stockService.trouverHistoriqueMouvements(stock.getIdStock());
        return historique.isEmpty() ? "-" : String.valueOf(historique.get(0).getDateMouvement());
    }

    private void chargerDonnees() {
        try {
            donnees.setAll(stockService.trouverTous());
            alertLabel.setText(construireResumeAlerte());
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors du chargement du stock : " + e.getMessage());
        }
    }

    private String construireResumeAlerte() {
        int rupture = stockService.trouverEnRupture().size();
        int faible = stockService.trouverStockFaible().size();
        if (rupture == 0 && faible == 0) {
            return "Aucune alerte de stock pour le moment.";
        }
        return rupture + " médicament(s) en rupture, " + faible + " en stock faible.";
    }
}
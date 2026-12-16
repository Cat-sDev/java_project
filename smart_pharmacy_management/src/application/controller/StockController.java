package application.controller;

import application.exception.DAOException;
import application.model.Mouvement;
import application.model.Stock;
import application.service.StockService;
import application.util.AlertUtil;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class StockController implements Initializable {

    @FXML private Label alertLabel;
    @FXML private TextField champRecherche;
    @FXML private TableView<Stock> stockTable;
    @FXML private TableColumn<Stock, String> colMedicament;
    @FXML private TableColumn<Stock, String> colType;
    @FXML private TableColumn<Stock, Number> colQuantite;
    @FXML private TableColumn<Stock, String> colDate;
    @FXML private TableColumn<Stock, String> colStatut;
    @FXML private Button boutonEntree;
    @FXML private Button boutonSortie;
    @FXML private Button boutonPeremption;
    @FXML private Button boutonHistorique;

    private final StockService stockService = new StockService();
    private final ObservableList<Stock> donnees = FXCollections.observableArrayList();
    private final FilteredList<Stock> donneesFiltrees = new FilteredList<>(donnees, stock -> true);
    // Dates pré-formatées, chargées en une requête : évite une requête SQL par
    // cellule (et donc par ligne recréée à chaque défilement du tableau).
    private final Map<Integer, String> datesDernierMouvement = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        configurerBoutonsSelonSelection();
        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> filtrerStock(nouveau));
        chargerDonnees();
    }

    private void configurerColonnes() {
        colMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament().getNomMedicament()));

        colType.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament().getTypeVente()));

        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantiteStockDisponible"));

        colDate.setCellValueFactory(data -> new SimpleStringProperty(
                datesDernierMouvement.getOrDefault(data.getValue().getIdStock(), "-")));

        colStatut.setCellValueFactory(data -> new SimpleStringProperty(
                stockService.niveauStock(data.getValue())));
        colStatut.setCellFactory(colonne -> new TableCell<Stock, String>() {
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

        stockTable.setItems(donneesFiltrees);
        stockTable.setPlaceholder(new Label("Aucun médicament ne correspond à la recherche."));
    }

    private void filtrerStock(String motCle) {
        String filtre = motCle == null ? "" : motCle.trim().toLowerCase();
        donneesFiltrees.setPredicate(stock -> filtre.isEmpty()
                || contient(stock.getMedicament().getNomMedicament(), filtre)
                || contient(stock.getMedicament().getTypeVente(), filtre)
                || contient(stockService.niveauStock(stock), filtre));
    }

    private boolean contient(String valeur, String filtre) {
        return valeur != null && valeur.toLowerCase().contains(filtre);
    }

    private String classeStatut(String statut) {
        return switch (statut) {
            case "Rupture" -> "badge-danger";
            case "Stock faible" -> "badge-warning";
            default -> "badge-success";
        };
    }

    private String classeStatut(String statut) {
        return switch (statut) {
            case "Rupture" -> "badge-danger";
            case "Stock faible" -> "badge-warning";
            default -> "badge-success";
        };
    }

    // Les boutons ne s'activent que si une ligne est réellement sélectionnée —
    // évite un clic sur "Entrée"/"Sortie" sans savoir sur quel médicament agir.
    private void configurerBoutonsSelonSelection() {
        stockTable.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> {
            boolean uneSelection = nouveau != null;
            boutonEntree.setDisable(!uneSelection);
            boutonSortie.setDisable(!uneSelection);
            // "Sortie péremption" n'a de sens que sur un produit réellement expiré.
            boutonPeremption.setDisable(!uneSelection || !estExpire(nouveau));
            boutonHistorique.setDisable(!uneSelection);
        });
    }

    private boolean estExpire(Stock stock) {
        return stock.getMedicament() != null
                && stock.getMedicament().getDateDExpirationMedicament() != null
                && stock.getMedicament().getDateDExpirationMedicament().toLocalDate()
                        .isBefore(java.time.LocalDate.now());
    }

    private void chargerDonnees() {
        try {
            datesDernierMouvement.clear();
            stockService.trouverDernieresDatesMouvements()
                    .forEach((idStock, date) -> datesDernierMouvement.put(idStock, formaterDate(date)));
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

    @FXML
    private void ouvrirEntree() {
        enregistrerMouvement("Entrée de stock", true);
    }

    @FXML
    private void ouvrirSortie() {
        enregistrerMouvement("Sortie de stock", false);
    }

    // Retire TOUT le stock restant d'un produit expiré, avec mouvement PEREMPTION
    // (section 5.1 : un produit périmé ne reste pas sur les rayons ni dans les calculs).
    @FXML
    private void ouvrirPeremption() {
        Stock stockSelectionne = stockTable.getSelectionModel().getSelectedItem();
        if (stockSelectionne == null) return;

        int quantite = stockSelectionne.getQuantiteStockDisponible();
        if (quantite == 0) {
            AlertUtil.info("Le stock de \"" + stockSelectionne.getMedicament().getNomMedicament() + "\" est déjà à zéro.");
            return;
        }

        boolean confirme = AlertUtil.confirmer(
                "\"" + stockSelectionne.getMedicament().getNomMedicament() + "\" est expiré.\n"
                        + "Retirer les " + quantite + " unité(s) restante(s) du stock (destruction) ?");
        if (!confirme) return;

        try {
            stockService.enregistrerSortiePourPeremption(stockSelectionne.getMedicament().getIdMedicament());
            AlertUtil.info("Stock soldé et mouvement PEREMPTION enregistré.");
            chargerDonnees();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    // Factorise Entrée/Sortie : même dialogue de saisie de quantité, seule la méthode
    // du service appelée diffère — même principe DRY que StockDAOImp.enregistrerMouvement().
    private void enregistrerMouvement(String titre, boolean estEntree) {
        Stock stockSelectionne = stockTable.getSelectionModel().getSelectedItem();
        if (stockSelectionne == null) return; // ne devrait pas arriver, bouton désactivé sinon

        String nomMedicament = stockSelectionne.getMedicament().getNomMedicament();
        AlertUtil.saisieTexte(titre, "Quantité pour \"" + nomMedicament + "\" :", null)
                .ifPresent(texteQuantite -> {
            try {
                int quantite = Integer.parseInt(texteQuantite.trim());
                Integer idMedicament = stockSelectionne.getMedicament().getIdMedicament();

                if (estEntree) {
                    stockService.enregistrerEntree(idMedicament, quantite);
                } else {
                    stockService.enregistrerSortie(idMedicament, quantite);
                }

                chargerDonnees(); // rafraîchit la quantité et le statut affichés
            } catch (NumberFormatException e) {
                AlertUtil.erreur("Quantité invalide.");
            } catch (DAOException e) {
                // Message venant directement de StockDAOImp (ex. "Stock insuffisant : ...")
                // ou de AccessControl (ex. rôle non autorisé).
                AlertUtil.erreur(e.getMessage());
            }
        });
    }

    @FXML
    private void ouvrirHistorique() {
        Stock stockSelectionne = stockTable.getSelectionModel().getSelectedItem();
        if (stockSelectionne == null) return;

        List<Mouvement> historique = stockService.trouverHistoriqueMouvements(stockSelectionne.getIdStock());

        TableView<Mouvement> table = new TableView<>(FXCollections.observableArrayList(historique));
        table.getStyleClass().add("data-table");
        table.setPrefHeight(320);
        table.setPlaceholder(new Label("Aucun mouvement enregistré pour ce médicament."));

        TableColumn<Mouvement, String> colDate = new TableColumn<>("Date");
        colDate.setPrefWidth(140);
        colDate.setCellValueFactory(d -> new SimpleStringProperty(formaterDate(d.getValue().getDateMouvement())));
        colDate.getStyleClass().add("col-texte");

        TableColumn<Mouvement, String> colType = new TableColumn<>("Type de mouvement");
        colType.setPrefWidth(180);
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTypeMouvement()));
        colType.getStyleClass().add("col-texte");

        TableColumn<Mouvement, Number> colQuantite = new TableColumn<>("Quantité");
        colQuantite.setPrefWidth(110);
        colQuantite.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantiteMouvement()));
        colQuantite.getStyleClass().add("col-nombre");

        table.getColumns().addAll(colDate, colType, colQuantite);

        AlertUtil.information("Historique des mouvements",
                stockSelectionne.getMedicament().getNomMedicament(), table);
    }

    private String formaterDate(java.sql.Date date) {
        return date == null ? "-" : date.toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
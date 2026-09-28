package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.model.DetailVente;
import application.model.Medicament;
import application.model.Reservation;
import application.model.Stock;
import application.model.Vente;
import application.service.ClientService;
import application.service.MedicamentService;
import application.service.ReservationService;
import application.service.StockService;
import application.service.VenteService;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.StringConverter;
import javafx.util.converter.IntegerStringConverter;

import java.net.URL;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class VenteController implements Initializable {

    @FXML private Label labelNumeroVente;
    @FXML private ComboBox<Client> comboClient;

    @FXML private TableView<Reservation> tableDemandes;
    @FXML private TableColumn<Reservation, String> colDemandeMedicament;
    @FXML private TableColumn<Reservation, String> colDemandeType;
    @FXML private TableColumn<Reservation, Number> colDemandeQuantite;
    @FXML private TableColumn<Reservation, String> colDemandeDate;
    @FXML private Button boutonConfirmer;
    @FXML private Button boutonRefuser;

    @FXML private TextField champRechercheMedicament;
    @FXML private TableView<LignePanier> tablePanier;
    @FXML private TableColumn<LignePanier, String> colMedicament;
    @FXML private TableColumn<LignePanier, String> colOrigine;
    @FXML private TableColumn<LignePanier, Number> colStockDisponible;
    @FXML private TableColumn<LignePanier, Number> colPrixUnitaire;
    @FXML private TableColumn<LignePanier, Integer> colQuantite;
    @FXML private TableColumn<LignePanier, Number> colSousTotal;
    @FXML private TableColumn<LignePanier, String> colEtat;
    @FXML private TableColumn<LignePanier, Void> colOrdonnance;
    @FXML private TableColumn<LignePanier, Void> colSupprimer;
    @FXML private Label labelTotal;

    private final ClientService clientService = new ClientService();
    private final MedicamentService medicamentService = new MedicamentService();
    private final StockService stockService = new StockService();
    private final ReservationService reservationService = new ReservationService();
    private final VenteService venteService = new VenteService();

    private final ObservableList<Reservation> demandesEnAttente = FXCollections.observableArrayList();
    private final ObservableList<LignePanier> panier = FXCollections.observableArrayList();
    // Toutes les demandes "Confirmée" déjà affichées : sert à ne jamais ré-ajouter
    // une ligne que le pharmacien a retirée, et à savoir lesquelles refuser à la validation.
    private final List<Reservation> demandesConfirmeesChargees = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        comboClient.setItems(FXCollections.observableArrayList(clientService.trouverTous()));
        comboClient.setConverter(new StringConverter<>() {
            @Override public String toString(Client c) { return c == null ? "" : c.getPrenom() + " " + c.getNom(); }
            @Override public Client fromString(String s) { return null; }
        });
        comboClient.valueProperty().addListener((obs, ancien, nouveau) -> changerDeClient());

        configurerTableDemandes();
        configurerColonnesPanier();
        tableDemandes.setItems(demandesEnAttente);
        tablePanier.setItems(panier);
    }

    // ------------------------------------------------------------------ demandes

    private void configurerTableDemandes() {
        colDemandeMedicament.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicament().getNomMedicament()));
        colDemandeType.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getMedicament().getTypeVente())));
        colDemandeQuantite.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantite()));
        colDemandeDate.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDateReservation())));

        tableDemandes.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> {
            boolean aucuneSelection = nouveau == null;
            boutonConfirmer.setDisable(aucuneSelection);
            boutonRefuser.setDisable(aucuneSelection);
        });
    }

    // Changer de client repart d'un écran propre : le panier d'un client ne doit
    // jamais se mélanger avec celui du suivant.
    private void changerDeClient() {
        panier.clear();
        demandesEnAttente.clear();
        demandesConfirmeesChargees.clear();
        recalculerTotal();
        if (comboClient.getValue() != null) {
            rechargerDemandes();
        }
    }

    private void rechargerDemandes() {
        Client client = comboClient.getValue();
        if (client == null) return;

        try {
            demandesEnAttente.setAll(reservationService.trouverEnAttente(client));

            for (Reservation confirmee : reservationService.trouverConfirmees(client)) {
                boolean dejaCharge = demandesConfirmeesChargees.stream()
                        .anyMatch(d -> d.getIdReservation().equals(confirmee.getIdReservation()));
                if (!dejaCharge) {
                    demandesConfirmeesChargees.add(confirmee);
                    Stock stock = stockService.trouverParMedicament(confirmee.getMedicament().getIdMedicament());
                    int disponible = stock != null ? stock.getQuantiteStockDisponible() : 0;
                    panier.add(new LignePanier(confirmee.getMedicament(), disponible, confirmee.getQuantite(), confirmee));
                }
            }
            recalculerTotal();
        } catch (DAOException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void confirmerDemande() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        boolean ordonnanceVerifiee = false;
        if (medicamentService.estExpire(selection.getMedicament())) {
            new Alert(Alert.AlertType.WARNING,
                    "Ce médicament est expiré : la demande ne peut pas être confirmée.").showAndWait();
            return;
        }
        if ("Ordonnance".equals(selection.getMedicament().getTypeVente())) {
            Alert question = new Alert(Alert.AlertType.CONFIRMATION,
                    "\"" + selection.getMedicament().getNomMedicament() + "\" nécessite une ordonnance.\n"
                            + "Avez-vous vérifié l'ordonnance du client ?", ButtonType.YES, ButtonType.NO);
            Optional<ButtonType> reponse = question.showAndWait();
            if (reponse.isEmpty() || reponse.get() != ButtonType.YES) return;
            ordonnanceVerifiee = true;
        }

        try {
            reservationService.confirmer(selection.getIdReservation(), ordonnanceVerifiee);
            rechargerDemandes(); // la demande passe dans le panier de vente
        } catch (DAOException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void refuserDemande() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Refuser la demande de \"" + selection.getMedicament().getNomMedicament() + "\" ?");
        Optional<ButtonType> reponse = confirmation.showAndWait();
        if (reponse.isEmpty() || reponse.get() != ButtonType.OK) return;

        try {
            reservationService.refuser(selection.getIdReservation());
            rechargerDemandes();
        } catch (DAOException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    // ------------------------------------------------------------------ panier

    private void configurerColonnesPanier() {
        // Nom du médicament teinté en rouge si le produit est expiré : le pharmacien
        // le voit avant même de valider la vente (le refus doit aussi venir du service).
        colMedicament.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setText(null);
                    return;
                }
                LignePanier ligne = getTableView().getItems().get(getIndex());
                setText(ligne.getMedicament().getNomMedicament());
                setTextFill(medicamentService.estExpire(ligne.getMedicament())
                        ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.BLACK);
            }
        });
        colOrigine.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSource() != null ? "Demande" : "Comptoir"));
        colStockDisponible.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStockDisponible()));
        colPrixUnitaire.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrixUnitaire()));
        colSousTotal.setCellValueFactory(d -> d.getValue().sousTotalProperty());
        colEtat.setCellValueFactory(d -> new SimpleStringProperty(
                medicamentService.niveauExpiration(d.getValue().getMedicament())));

        // Quantité éditable (double-clic, Entrée pour valider).
        colQuantite.setCellValueFactory(d -> d.getValue().quantiteProperty().asObject());
        colQuantite.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colQuantite.setOnEditCommit(evenement -> {
            LignePanier ligne = evenement.getRowValue();
            Integer nouvelleQuantite = evenement.getNewValue();

            if (nouvelleQuantite == null || nouvelleQuantite <= 0) {
                new Alert(Alert.AlertType.WARNING, "La quantité doit être supérieure à 0. Pour retirer la ligne, utilisez la corbeille.").showAndWait();
                tablePanier.refresh();
                return;
            }
            // Vérification de confort : la vraie limite est réappliquée à la validation
            // (VenteService pour la quantité demandée, StockDAOImp pour le stock).
            if (nouvelleQuantite > ligne.getQuantiteMax()) {
                new Alert(Alert.AlertType.WARNING, "Quantité maximale pour cette ligne : " + ligne.getQuantiteMax() + ".").showAndWait();
                tablePanier.refresh();
                return;
            }
            ligne.setQuantite(nouvelleQuantite);
            recalculerTotal();
        });

        // Case "Ordonnance vérifiée" : uniquement pour un médicament sur ordonnance.
        // Cochée et verrouillée pour une ligne venue d'une demande (vérifiée à la confirmation).
        colOrdonnance.setCellFactory(colonne -> new TableCell<>() {
            private final CheckBox caseVerification = new CheckBox();
            {
                caseVerification.setOnAction(e -> {
                    LignePanier ligne = getTableView().getItems().get(getIndex());
                    ligne.setOrdonnanceVerifiee(caseVerification.isSelected());
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                LignePanier ligne = getTableView().getItems().get(getIndex());
                boolean surOrdonnance = "Ordonnance".equals(ligne.getMedicament().getTypeVente());
                caseVerification.setSelected(ligne.isOrdonnanceVerifiee());
                caseVerification.setDisable(ligne.getSource() != null);
                setGraphic(surOrdonnance ? caseVerification : null);
            }
        });

        colSupprimer.setCellFactory(colonne -> new TableCell<>() {
            private final Button bouton = new Button("🗑");
            { bouton.setOnAction(e -> retirerDuPanier(getTableView().getItems().get(getIndex()))); }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : bouton);
            }
        });
    }

    private void retirerDuPanier(LignePanier ligne) {
        if (ligne.getSource() != null) {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                    "Cette ligne vient d'une demande du client.\n"
                            + "Si vous la retirez, la demande sera marquée « Refusée » à la validation de la vente.");
            Optional<ButtonType> reponse = confirmation.showAndWait();
            if (reponse.isEmpty() || reponse.get() != ButtonType.OK) return;
        }
        panier.remove(ligne);
        recalculerTotal();
    }

    @FXML
    private void ajouterAuPanier() {
        String recherche = champRechercheMedicament.getText();
        if (recherche == null || recherche.isBlank()) return;

        List<Medicament> resultats = medicamentService.rechercherParNom(recherche);
        if (resultats.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Aucun médicament trouvé.").showAndWait();
            return;
        }
        Medicament medicament = resultats.get(0);

        if (medicamentService.estExpire(medicament)) {
            new Alert(Alert.AlertType.WARNING,
                    "\"" + medicament.getNomMedicament() + "\" est expiré et ne peut pas être vendu.").showAndWait();
            champRechercheMedicament.clear();
            return;
        }

        Stock stock = stockService.trouverParMedicament(medicament.getIdMedicament());
        int disponible = stock != null ? stock.getQuantiteStockDisponible() : 0;
        if (disponible <= 0) {
            new Alert(Alert.AlertType.WARNING, "Ce médicament est en rupture de stock.").showAndWait();
            return;
        }

        // Pas de limite de médicaments par vente (sections 4.6 / 10).
        // On ne fusionne qu'avec une ligne de comptoir : une ligne venue d'une demande
        // garde sa propre quantité, liée à cette demande.
        for (LignePanier ligne : panier) {
            if (ligne.getSource() == null
                    && ligne.getMedicament().getIdMedicament().equals(medicament.getIdMedicament())) {
                if (ligne.getQuantite() + 1 > ligne.getQuantiteMax()) {
                    new Alert(Alert.AlertType.WARNING, "Stock disponible insuffisant.").showAndWait();
                    return;
                }
                ligne.setQuantite(ligne.getQuantite() + 1);
                recalculerTotal();
                champRechercheMedicament.clear();
                return;
            }
        }

        panier.add(new LignePanier(medicament, disponible, 1, null));
        recalculerTotal();
        champRechercheMedicament.clear();
    }

    private void recalculerTotal() {
        double total = panier.stream().mapToDouble(LignePanier::getSousTotal).sum();
        labelTotal.setText(String.format("%.0f FCFA", total));
    }

    // ------------------------------------------------------------------ validation

    @FXML
    private void validerVente() {
        try {
            List<DetailVente> lignes = panier.stream().map(LignePanier::versDetailVente).toList();
            Vente vente = venteService.enregistrerVente(
                    comboClient.getValue(), lignes, new ArrayList<>(demandesConfirmeesChargees));

            labelNumeroVente.setText("VT-" + Year.now().getValue() + "-" + String.format("%04d", vente.getIdVente()));
            new Alert(Alert.AlertType.INFORMATION, "Vente enregistrée avec succès.").showAndWait();
            comboClient.setValue(null); // déclenche changerDeClient() : écran remis à zéro
        } catch (DAOException e) {
            // Ex. "Stock insuffisant...", "Le médicament X est expiré", "Veuillez sélectionner un client."
            // Tout est annulé côté base : les demandes restent "Confirmée".
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    // ------------------------------------------------------------------ ligne de panier

    public static class LignePanier {
        private final Medicament medicament;
        private final int stockDisponible;
        private final double prixUnitaire;
        private final Reservation source; // null = ligne ajoutée au comptoir
        private final SimpleIntegerProperty quantite;
        private final SimpleDoubleProperty sousTotal;
        private boolean ordonnanceVerifiee;

        public LignePanier(Medicament medicament, int stockDisponible, int quantiteInitiale, Reservation source) {
            this.medicament = medicament;
            this.stockDisponible = stockDisponible;
            this.prixUnitaire = medicament.getPrixDeVenteMedicament();
            this.source = source;
            this.quantite = new SimpleIntegerProperty(quantiteInitiale);
            this.sousTotal = new SimpleDoubleProperty(quantiteInitiale * prixUnitaire);
            // Une demande confirmée a déjà eu son ordonnance vérifiée à la confirmation.
            this.ordonnanceVerifiee = source != null;
        }

        public Medicament getMedicament() { return medicament; }
        public int getStockDisponible() { return stockDisponible; }
        public double getPrixUnitaire() { return prixUnitaire; }
        public Reservation getSource() { return source; }

        // Ligne de demande : jamais plus que demandé, ni plus que le stock.
        public int getQuantiteMax() {
            return source == null ? stockDisponible : Math.min(stockDisponible, source.getQuantite());
        }

        public int getQuantite() { return quantite.get(); }
        public void setQuantite(int q) { quantite.set(q); sousTotal.set(q * prixUnitaire); }
        public SimpleIntegerProperty quantiteProperty() { return quantite; }

        public double getSousTotal() { return sousTotal.get(); }
        public SimpleDoubleProperty sousTotalProperty() { return sousTotal; }

        public boolean isOrdonnanceVerifiee() { return ordonnanceVerifiee; }
        public void setOrdonnanceVerifiee(boolean v) { this.ordonnanceVerifiee = v; }

        DetailVente versDetailVente() {
            DetailVente d = new DetailVente(medicament, quantite.get(), prixUnitaire);
            d.setOrdonnanceVerifiee(ordonnanceVerifiee);
            d.setReservationOrigine(source);
            return d;
        }
    }
}
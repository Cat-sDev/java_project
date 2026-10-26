package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.model.DetailVente;
import application.model.Medicament;
import application.model.Ordonnance;
import application.model.Reservation;
import application.model.ResumeDemandesClient;
import application.model.Stock;
import application.model.Vente;
import application.service.ClientService;
import application.service.MedicamentService;
import application.service.OrdonnanceService;
import application.service.ReservationService;
import application.service.StockService;
import application.service.SuiviDemandes;
import application.service.VenteService;

import application.util.AlertUtil;
import application.util.DelaiReservation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.StringConverter;
import javafx.util.converter.IntegerStringConverter;

import java.net.URL;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.time.Year;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ResourceBundle;

public class VenteController implements Initializable {

    private static final String FILTRE_TOUTES = "Toutes";
    private static final String FILTRE_A_CONFIRMER = "À confirmer";
    private static final String FILTRE_A_VENDRE = "À vendre";

    @FXML private Label labelNumeroVente;
    @FXML private Label labelClientCourant;
    @FXML private ComboBox<Client> comboClient;

    // NOUVEAU : la file des demandes
    @FXML private ComboBox<String> comboFiltre;
    @FXML private TableView<ResumeDemandesClient> tableFile;
    @FXML private TableColumn<ResumeDemandesClient, String> colFileClient;
    @FXML private TableColumn<ResumeDemandesClient, Number> colFileEnAttente;
    @FXML private TableColumn<ResumeDemandesClient, Number> colFileConfirmees;
    @FXML private TableColumn<ResumeDemandesClient, String> colFileDepuis;
    @FXML private TableColumn<ResumeDemandesClient, String> colFileDelai;
    @FXML private Button boutonTraiter;

    @FXML private VBox panneauDemandes;
    @FXML private TableView<Reservation> tableDemandes;
    @FXML private TableColumn<Reservation, String> colDemandeNumero;
    @FXML private TableColumn<Reservation, String> colDemandeMedicament;
    @FXML private TableColumn<Reservation, String> colDemandeType;
    @FXML private TableColumn<Reservation, Number> colDemandeQuantite;
    @FXML private TableColumn<Reservation, String> colDemandeDate;
    @FXML private TableColumn<Reservation, String> colDemandeDelai;
    @FXML private Button boutonVoirOrdonnance;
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
    @FXML private TableColumn<LignePanier, Void> colOrdonnance;
    @FXML private TableColumn<LignePanier, Void> colSupprimer;
    @FXML private Label labelTotal;

    private final ClientService clientService = new ClientService();
    private final MedicamentService medicamentService = new MedicamentService();
    private final StockService stockService = new StockService();
    private final ReservationService reservationService = new ReservationService();
    private final OrdonnanceService ordonnanceService = new OrdonnanceService();
    private final VenteService venteService = new VenteService();

    private final ObservableList<Reservation> demandesEnAttente = FXCollections.observableArrayList();
    private final ObservableList<LignePanier> panier = FXCollections.observableArrayList();
    private final List<Reservation> demandesConfirmeesChargees = new ArrayList<>();
    private final Timeline rafraichissementDelais =
            new Timeline(new KeyFrame(Duration.seconds(30), e -> rafraichirDelais()));

    // NOUVEAU : vue filtrée de la liste partagée alimentée par SuiviDemandes.
    private final FilteredList<ResumeDemandesClient> fileFiltree =
            new FilteredList<>(SuiviDemandes.getResumes());

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        comboClient.setItems(FXCollections.observableArrayList(clientService.trouverTous()));
        comboClient.setConverter(new StringConverter<>() {
            @Override public String toString(Client c) { return c == null ? "" : nomComplet(c); }
            @Override public Client fromString(String s) { return null; }
        });
        comboClient.valueProperty().addListener((obs, ancien, nouveau) -> changerDeClient());

        configurerFile();
        configurerTableDemandes();
        configurerColonnesPanier();
        tableDemandes.setItems(demandesEnAttente);
        tablePanier.setItems(panier);

        // NOUVEAU : le panneau des demandes n'apparaît que s'il y a quelque chose à traiter.
        panneauDemandes.visibleProperty().bind(Bindings.isNotEmpty(demandesEnAttente));
        panneauDemandes.managedProperty().bind(panneauDemandes.visibleProperty());

        rafraichissementDelais.setCycleCount(Timeline.INDEFINITE);
        tableDemandes.sceneProperty().addListener((obs, ancienne, nouvelle) -> {
            if (nouvelle == null) {
                rafraichissementDelais.stop();
            } else {
                rafraichissementDelais.play();
            }
        });
    }


    private void configurerFile() {
        comboFiltre.setItems(FXCollections.observableArrayList(FILTRE_TOUTES, FILTRE_A_CONFIRMER, FILTRE_A_VENDRE));
        comboFiltre.setValue(FILTRE_TOUTES);
        comboFiltre.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltre());
        appliquerFiltre();

        colFileClient.setCellValueFactory(d -> new SimpleStringProperty(nomComplet(d.getValue().getClient())));
        colFileEnAttente.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getEnAttente()));
        colFileConfirmees.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getConfirmees()));
        colFileDepuis.setCellValueFactory(d -> new SimpleStringProperty(formaterDate(d.getValue().getPlusAncienne())));
        colFileDelai.setCellValueFactory(d -> new SimpleStringProperty(
                DelaiReservation.libelleDepuis(d.getValue().getPlusAncienne())));
        colFileDelai.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String delai, boolean vide) {
                super.updateItem(delai, vide);
                if (vide || delai == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(delai);
                    ResumeDemandesClient resume = getTableRow() == null ? null : getTableRow().getItem();
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + (resume == null ? "#6b7280"
                                    : DelaiReservation.couleurDepuis(resume.getPlusAncienne()))
                            + ";");
                }
            }
        });

        tableFile.setItems(fileFiltree);
        tableFile.setPlaceholder(new Label("Aucune demande à traiter."));
        tableFile.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> boutonTraiter.setDisable(nouveau == null));
        tableFile.setOnMouseClicked(e -> { if (e.getClickCount() == 2) traiterSelection(); });
    }

    private void appliquerFiltre() {
        String filtre = comboFiltre.getValue();
        fileFiltree.setPredicate(resume -> {
            if (FILTRE_A_CONFIRMER.equals(filtre)) return resume.getEnAttente() > 0;
            if (FILTRE_A_VENDRE.equals(filtre)) return resume.getConfirmees() > 0;
            return true;
        });
    }

    @FXML
    private void traiterSelection() {
        ResumeDemandesClient selection = tableFile.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        Integer idCible = selection.getClient().getIdClient();
        Client actuel = comboClient.getValue();

        // Déjà sur ce client : on recharge simplement ses demandes.
        if (actuel != null && actuel.getIdClient().equals(idCible)) {
            rechargerDemandes();
            return;
        }
        // Un panier est en cours pour quelqu'un d'autre : on demande avant de l'abandonner.
        if (!panier.isEmpty() && !confirmerAbandon()) return;

        Client aSelectionner = comboClient.getItems().stream()
                .filter(c -> c.getIdClient().equals(idCible))
                .findFirst().orElse(selection.getClient());
        // Le listener de comboClient (changerDeClient) charge ses demandes et son panier.
        comboClient.setValue(aSelectionner);
    }

    private boolean confirmerAbandon() {
        return AlertUtil.confirmer("Une vente est en cours. L'abandonner pour traiter un autre client ?");
    }


    private void configurerTableDemandes() {
        colDemandeNumero.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroReservation()));
        colDemandeMedicament.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicament().getNomMedicament()));
        colDemandeType.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getMedicament().getTypeVente())));
        colDemandeQuantite.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantite()));
        colDemandeDate.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDateReservation())));
        colDemandeDelai.setCellValueFactory(d -> new SimpleStringProperty(
                DelaiReservation.libelle(d.getValue())));
        colDemandeDelai.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String delai, boolean vide) {
                super.updateItem(delai, vide);
                if (vide || delai == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(delai);
                    Reservation reservation = getTableRow() == null ? null : getTableRow().getItem();
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + (reservation == null ? "#6b7280" : DelaiReservation.couleur(reservation))
                            + ";");
                }
            }
        });

        tableDemandes.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> {
            boolean aucuneSelection = nouveau == null;
            boutonVoirOrdonnance.setDisable(aucuneSelection || nouveau.getIdOrdonnance() == null);
            boutonConfirmer.setDisable(aucuneSelection);
            boutonRefuser.setDisable(aucuneSelection);
        });
    }

    private void changerDeClient() {
        panier.clear();
        demandesEnAttente.clear();
        demandesConfirmeesChargees.clear();
        recalculerTotal();

        Client client = comboClient.getValue();
        labelClientCourant.setText(client == null
                ? "Aucun client sélectionné"
                : "Vente pour : " + nomComplet(client));
        if (client != null) {
            rechargerDemandes();
        }
    }

    private void rechargerDemandes() {
        rechargerDemandes(false);
    }

    private void rechargerDemandes(boolean silencieux) {
        Client client = comboClient.getValue();
        if (client == null) return;

        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        Integer idSelection = selection == null ? null : selection.getIdReservation();

        try {
            demandesEnAttente.setAll(reservationService.trouverEnAttente(client));
            List<Reservation> confirmees = reservationService.trouverConfirmees(client);
            Set<Integer> idsConfirmees = new HashSet<>();
            for (Reservation confirmee : confirmees) {
                idsConfirmees.add(confirmee.getIdReservation());
            }
            demandesConfirmeesChargees.removeIf(d -> !idsConfirmees.contains(d.getIdReservation()));
            panier.removeIf(l -> l.getSource() != null
                    && !idsConfirmees.contains(l.getSource().getIdReservation()));

            for (Reservation confirmee : confirmees) {
                boolean dejaCharge = demandesConfirmeesChargees.stream()
                        .anyMatch(d -> d.getIdReservation().equals(confirmee.getIdReservation()));
                if (!dejaCharge) {
                    demandesConfirmeesChargees.add(confirmee);
                    Stock stock = stockService.trouverParMedicament(confirmee.getMedicament().getIdMedicament());
                    int disponible = stock != null ? stock.getQuantiteStockDisponible() : 0;
                    panier.add(new LignePanier(confirmee.getMedicament(), disponible, confirmee.getQuantite(), confirmee));
                }
            }
            if (idSelection != null) {
                demandesEnAttente.stream()
                        .filter(demande -> idSelection.equals(demande.getIdReservation()))
                        .findFirst()
                        .ifPresent(demande -> tableDemandes.getSelectionModel().select(demande));
            }
            recalculerTotal();
        } catch (DAOException e) {
            if (!silencieux) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }

    private void rafraichirDelais() {
        tableFile.refresh();
        if (comboClient.getValue() == null) return;
        rechargerDemandes(true);
    }

    @FXML
    private void confirmerDemande() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        boolean ordonnanceVerifiee = false;
        if ("Ordonnance".equals(selection.getMedicament().getTypeVente())) {
            if (selection.getIdOrdonnance() != null) {
                try {
                    Ordonnance ordonnance = ordonnanceService.trouverParId(selection.getIdOrdonnance());
                    if (!Ordonnance.STATUT_VALIDEE.equals(ordonnance.getStatut())) {
                        AlertUtil.avertissement("Consultez et validez l'ordonnance avec le bouton "
                                + "« Voir l'ordonnance » avant de confirmer cette demande.");
                        return;
                    }
                } catch (DAOException e) {
                    AlertUtil.erreur(e.getMessage());
                    return;
                }
            } else if (!AlertUtil.confirmer("\"" + selection.getMedicament().getNomMedicament()
                    + "\" nécessite une ordonnance.\nAvez-vous vérifié l'ordonnance du client ?")) {
                return;
            } else {
                ordonnanceVerifiee = true;
            }
        }

        try {
            reservationService.confirmer(selection.getIdReservation(), ordonnanceVerifiee);
            rechargerDemandes();
            SuiviDemandes.rafraichir();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void voirOrdonnance() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null || selection.getIdOrdonnance() == null) return;

        try {
            Ordonnance ordonnance = ordonnanceService.trouverParId(selection.getIdOrdonnance());
            Path fichier = ordonnanceService.creerFichierTemporaire(ordonnance);
            ouvrirFichier(fichier);

            if (Ordonnance.STATUT_EN_ATTENTE.equals(ordonnance.getStatut())) {
                if (AlertUtil.confirmer("L'ordonnance de " + ordonnance.getNomOriginal()
                        + " est-elle valide ?\nOui : la valider pour confirmer les demandes concernées.")) {
                    ordonnanceService.valider(ordonnance.getIdOrdonnance());
                    AlertUtil.succes("Ordonnance validée.");
                } else if (AlertUtil.confirmer("Marquer cette ordonnance comme refusée ?\n"
                        + "Les demandes concernées ne pourront plus être confirmées.")) {
                    ordonnanceService.refuser(ordonnance.getIdOrdonnance());
                    AlertUtil.avertissement("Ordonnance refusée. Refusez maintenant les demandes concernées.");
                }
            }
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir l'ordonnance : " + e.getMessage());
        }
    }

    private void ouvrirFichier(Path fichier) {
        if (!java.awt.Desktop.isDesktopSupported()
                || !java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
            AlertUtil.info("Ordonnance enregistrée ici :\n" + fichier.toAbsolutePath());
            return;
        }

        Thread ouvreur = new Thread(() -> {
            try {
                java.awt.Desktop.getDesktop().open(fichier.toFile());
            } catch (Exception e) {
                Platform.runLater(() -> AlertUtil.erreur("Impossible d'ouvrir l'ordonnance : "
                        + e.getMessage()));
            }
        }, "ouverture-ordonnance");
        ouvreur.setDaemon(true);
        ouvreur.start();
    }

    @FXML
    private void refuserDemande() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        if (!AlertUtil.confirmer("Refuser la demande de \""
                + selection.getMedicament().getNomMedicament() + "\" ?")) {
            return;
        }

        try {
            reservationService.refuser(selection.getIdReservation());
            rechargerDemandes();
            SuiviDemandes.rafraichir();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }


    private void configurerColonnesPanier() {
        colMedicament.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicament().getNomMedicament()));
        colOrigine.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSource() != null ? "Demande" : "Comptoir"));
        colStockDisponible.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStockDisponible()));
        colPrixUnitaire.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrixUnitaire()));
        colSousTotal.setCellValueFactory(d -> d.getValue().sousTotalProperty());

        colQuantite.setCellValueFactory(d -> d.getValue().quantiteProperty().asObject());
        colQuantite.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colQuantite.setOnEditCommit(evenement -> {
            LignePanier ligne = evenement.getRowValue();
            Integer nouvelleQuantite = evenement.getNewValue();

            if (nouvelleQuantite == null || nouvelleQuantite <= 0) {
                AlertUtil.avertissement("La quantité doit être supérieure à 0. Pour retirer la ligne, utilisez la corbeille.");
                tablePanier.refresh();
                return;
            }
            if (nouvelleQuantite > ligne.getQuantiteMax()) {
                AlertUtil.avertissement("Quantité maximale pour cette ligne : " + ligne.getQuantiteMax() + ".");
                tablePanier.refresh();
                return;
            }
            ligne.setQuantite(nouvelleQuantite);
            recalculerTotal();
        });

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
            {
                bouton.getStyleClass().addAll("btn-danger", "btn-small");
                bouton.setOnAction(e -> retirerDuPanier(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : bouton);
            }
        });
    }

    private void retirerDuPanier(LignePanier ligne) {
        if (ligne.getSource() != null
                && !AlertUtil.confirmer("Cette ligne vient d'une demande du client.\n"
                + "Si vous la retirez, la demande sera marquée « Refusée » à la validation de la vente.")) {
            return;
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
            AlertUtil.avertissement("Aucun médicament trouvé.");
            return;
        }
        Medicament medicament = resultats.get(0);

        Stock stock = stockService.trouverParMedicament(medicament.getIdMedicament());
        int disponible = stock != null ? stock.getQuantiteStockDisponible() : 0;
        if (disponible <= 0) {
            AlertUtil.avertissement("Ce médicament est en rupture de stock.");
            return;
        }

        // Pas de limite de médicaments par vente (sections 4.6 / 10).
        for (LignePanier ligne : panier) {
            if (ligne.getSource() == null
                    && ligne.getMedicament().getIdMedicament().equals(medicament.getIdMedicament())) {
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

        panier.add(new LignePanier(medicament, disponible, 1, null));
        recalculerTotal();
        champRechercheMedicament.clear();
    }

    private void recalculerTotal() {
        double total = panier.stream().mapToDouble(LignePanier::getSousTotal).sum();
        labelTotal.setText(String.format("%.0f FCFA", total));
    }


    @FXML
    private void validerVente() {
        try {
            List<DetailVente> lignes = panier.stream().map(LignePanier::versDetailVente).toList();
            Vente vente = venteService.enregistrerVente(
                    comboClient.getValue(), lignes, new ArrayList<>(demandesConfirmeesChargees));

            labelNumeroVente.setText("VT-" + Year.now().getValue() + "-" + String.format("%04d", vente.getIdVente()));
            AlertUtil.info("Vente enregistrée avec succès.");
            comboClient.setValue(null); // remet l'écran à zéro via changerDeClient()
            SuiviDemandes.rafraichir();
        } catch (DAOException e) {
            // Tout est annulé côté base : les demandes restent "Confirmée".
            AlertUtil.erreur(e.getMessage());
        }
    }


    private String nomComplet(Client client) {
        return client.getPrenom() + " " + client.getNom();
    }

    private String formaterDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat("dd/MM HH:mm").format(date);
    }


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
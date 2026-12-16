package application.controller;

import application.model.DetailVente;
import application.model.Vente;
import application.service.FactureDetailService;
import application.service.FactureService;
import application.util.AlertUtil;
import application.util.FacturePdfUtil;
import application.util.PharmacyConfig;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Predicate;

public class FactureController implements Initializable {

    // Sélection : deux listes (nouvelles / anciennes)
    @FXML private TextField champRecherche;
    @FXML private TabPane tabPane;
    @FXML private Tab tabNouvelles;
    @FXML private Tab tabAnciennes;

    @FXML private TableView<Vente> tableNouvelles;
    @FXML private TableColumn<Vente, String> colNouvNumero;
    @FXML private TableColumn<Vente, String> colNouvDate;
    @FXML private TableColumn<Vente, String> colNouvClient;
    @FXML private TableColumn<Vente, String> colNouvMontant;

    @FXML private TableView<Vente> tableAnciennes;
    @FXML private TableColumn<Vente, String> colAncNumero;
    @FXML private TableColumn<Vente, String> colAncDate;
    @FXML private TableColumn<Vente, String> colAncClient;
    @FXML private TableColumn<Vente, String> colAncMontant;

    // Aperçu de la facture
    @FXML private VBox factureZone;
    @FXML private Label lblNumeroVente;
    @FXML private Label lblNumeroFacture;
    @FXML private Label lblFacture;
    @FXML private Label lblDate;
    @FXML private Label lblClient;
    @FXML private Label lblPharmacien;
    @FXML private Label lblMontantTotal;
    @FXML private Label lblNomPharmacie;
    @FXML private Label lblAdressePharmacie;
    @FXML private Label lblTelephonePharmacie;
    @FXML private Label lblSignaturePharmacien;
    @FXML private Label lblCachetNom;
    @FXML private Label lblCachetDate;
    @FXML private Label lblStatutEdition;
    @FXML private TableView<LigneFacture> tableFacture;
    @FXML private TableColumn<LigneFacture, String> colMedicament;
    @FXML private TableColumn<LigneFacture, String> colQuantite;
    @FXML private TableColumn<LigneFacture, String> colPrixUnitaire;
    @FXML private TableColumn<LigneFacture, String> colTotal;
    @FXML private Button btnImprimer;
    @FXML private Button btnExporter;

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";

    private final FactureService factureService = new FactureService();
    private final ObservableList<Vente> nouvelles = FXCollections.observableArrayList();
    private final ObservableList<Vente> anciennes = FXCollections.observableArrayList();
    private final FilteredList<Vente> nouvellesFiltrees = new FilteredList<>(nouvelles, vente -> true);
    private final FilteredList<Vente> anciennesFiltrees = new FilteredList<>(anciennes, vente -> true);

    private FactureDetailService factureAffichee;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerTableVentes(tableNouvelles, nouvellesFiltrees, colNouvNumero, colNouvDate, colNouvClient, colNouvMontant,
                "Aucune nouvelle facture.");
        configurerTableVentes(tableAnciennes, anciennesFiltrees, colAncNumero, colAncDate, colAncClient, colAncMontant,
                "Aucune facture déjà éditée.");
        configurerTableFacture();
        chargerInformationsPharmacie();
        viderApercu();
        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> filtrerFactures(nouveau));
        chargerVentes();

        // Une seule sélection active à la fois, tous onglets confondus.
        tableNouvelles.getSelectionModel().selectedItemProperty().addListener((obs, ancienne, selectionnee) -> {
            if (selectionnee != null) {
                tableAnciennes.getSelectionModel().clearSelection();
                afficherFacture(selectionnee.getIdVente());
            }
        });
        tableAnciennes.getSelectionModel().selectedItemProperty().addListener((obs, ancienne, selectionnee) -> {
            if (selectionnee != null) {
                tableNouvelles.getSelectionModel().clearSelection();
                afficherFacture(selectionnee.getIdVente());
            }
        });
    }

    // ---------- Listes ----------

    private void configurerTableVentes(TableView<Vente> table, ObservableList<Vente> donnees,
                                       TableColumn<Vente, String> colNumero, TableColumn<Vente, String> colDate,
                                       TableColumn<Vente, String> colClient, TableColumn<Vente, String> colMontant,
                                       String messageVide) {
        colNumero.setCellValueFactory(data ->
                new SimpleStringProperty("VT-" + data.getValue().getIdVente()));
        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(formaterDate(data.getValue().getDateVente())));
        colClient.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getClient() != null ? data.getValue().getClient().getNomComplet() : ""));
        colMontant.setCellValueFactory(data ->
                new SimpleStringProperty(formaterMontant(data.getValue().getMontantTotalVente())));

        table.setItems(donnees);
        table.setPlaceholder(new Label(messageVide));
    }

    private void filtrerFactures(String motCle) {
        String filtre = motCle == null ? "" : motCle.trim().toLowerCase();
        Predicate<Vente> predicat = vente -> filtre.isEmpty()
                || contient("VT-" + vente.getIdVente(), filtre)
                || contient(vente.getClient() == null ? "" : vente.getClient().getNomComplet(), filtre)
                || contient(formaterDate(vente.getDateVente()), filtre);
        nouvellesFiltrees.setPredicate(predicat);
        anciennesFiltrees.setPredicate(predicat);
    }

    private boolean contient(String valeur, String filtre) {
        return valeur != null && valeur.toLowerCase().contains(filtre);
    }

    private void chargerVentes() {
        try {
            nouvelles.setAll(factureService.trouverVentesNouvelles());
            anciennes.setAll(factureService.trouverVentesAnciennes());
            tabNouvelles.setText("Nouvelles (" + nouvelles.size() + ")");
            tabAnciennes.setText("Anciennes (" + anciennes.size() + ")");
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors du chargement des factures : " + e.getMessage());
        }
    }

    // ---------- Aperçu ----------

    private void configurerTableFacture() {
        colMedicament.setCellValueFactory(data -> data.getValue().medicamentProperty());
        colQuantite.setCellValueFactory(data -> data.getValue().quantiteProperty());
        colPrixUnitaire.setCellValueFactory(data -> data.getValue().prixUnitaireProperty());
        colTotal.setCellValueFactory(data -> data.getValue().totalProperty());
    }

    private void chargerInformationsPharmacie() {
        lblNomPharmacie.setText(PharmacyConfig.getNom());
        lblAdressePharmacie.setText(PharmacyConfig.getAdresse());
        String telephone = PharmacyConfig.getTelephone();
        lblTelephonePharmacie.setText(telephone.isBlank() ? "" : "Tél : " + telephone);
        lblCachetNom.setText(PharmacyConfig.getNom());
    }

    private void afficherFacture(Integer idVente) {
        try {
            factureAffichee = factureService.obtenirFacturePourVente(idVente);
            Vente vente = factureAffichee.getVente();

            lblNumeroVente.setText("VT-" + vente.getIdVente());
            lblNumeroFacture.setText(factureAffichee.getFacture().getNumero());
            lblFacture.setText(factureAffichee.getFacture().getNumero());
            lblDate.setText(formaterDate(factureAffichee.getFacture().getDateFacture()));
            String pharmacien = vente.getPharmacien() != null
                    ? vente.getPharmacien().getPrenom() + " " + vente.getPharmacien().getNom() : "";
            lblClient.setText(vente.getClient() != null ? vente.getClient().getNomComplet() : "");
            lblPharmacien.setText(pharmacien);
            lblSignaturePharmacien.setText(pharmacien);
            lblCachetDate.setText(formaterDateCourte(factureAffichee.getFacture().getDateFacture()));
            lblMontantTotal.setText(formaterMontant(vente.getMontantTotalVente()));

            ObservableList<LigneFacture> lignes = FXCollections.observableArrayList();
            for (DetailVente detail : factureAffichee.getLignes()) {
                lignes.add(new LigneFacture(
                        detail.getMedicament().getNomMedicament(),
                        detail.getQuantiteDetailVente(),
                        detail.getPrixUnitaire(),
                        detail.getMontantDetailVente()));
            }
            tableFacture.setItems(lignes);

            lblStatutEdition.setText(factureAffichee.getFacture().isEditee()
                    ? "Déjà éditée le " + formaterDate(factureAffichee.getFacture().getDateEdition())
                    : "Nouvelle facture : jamais imprimée ni exportée.");

            btnImprimer.setDisable(false);
            btnExporter.setDisable(false);

        } catch (Exception e) {
            AlertUtil.erreur("Impossible de charger la facture : " + e.getMessage());
        }
    }

    private void viderApercu() {
        factureAffichee = null;
        lblNumeroVente.setText("");
        lblNumeroFacture.setText("");
        lblFacture.setText("");
        lblDate.setText("");
        lblClient.setText("");
        lblPharmacien.setText("");
        lblSignaturePharmacien.setText("");
        lblCachetDate.setText("");
        lblMontantTotal.setText("0 F");
        lblStatutEdition.setText("Sélectionnez une facture.");
        tableFacture.getItems().clear();
        btnImprimer.setDisable(true);
        btnExporter.setDisable(true);
    }

    // ---------- Impression ----------

    @FXML
    private void imprimerFacture(ActionEvent event) {
        if (factureAffichee == null) {
            AlertUtil.erreur("Sélectionnez d'abord une facture.");
            return;
        }

        PrinterJob travail = PrinterJob.createPrinterJob();
        if (travail == null) {
            AlertUtil.erreur("Aucune imprimante disponible.");
            return;
        }

        Stage fenetre = (Stage) ((Node) event.getSource()).getScene().getWindow();
        if (!travail.showPrintDialog(fenetre)) return;

        double largeurImprimable = travail.getJobSettings().getPageLayout().getPrintableWidth();
        double largeurZone = factureZone.getBoundsInParent().getWidth();
        if (largeurZone <= 0) largeurZone = factureZone.prefWidth(-1);

        Scale miseAEchelle = new Scale(1, 1);
        if (largeurZone > 0 && largeurZone > largeurImprimable) {
            double facteur = largeurImprimable / largeurZone;
            miseAEchelle = new Scale(facteur, facteur);
        }

        boolean reussi = false;
        factureZone.getTransforms().add(miseAEchelle);
        try {
            if (travail.printPage(factureZone)) {
                reussi = travail.endJob();
            } else {
                travail.cancelJob();
            }
        } finally {
            factureZone.getTransforms().remove(miseAEchelle);
        }

        // La facture ne devient "ancienne" que si l'impression a réellement abouti.
        if (reussi) {
            marquerEditeeEtActualiser();
        }
    }

    // ---------- Export PDF ----------

    @FXML
    private void exporterPdf(ActionEvent event) {
        if (factureAffichee == null) {
            AlertUtil.erreur("Sélectionnez d'abord une facture.");
            return;
        }

        String reference = lblNumeroFacture.getText();
        if (reference == null || reference.isBlank()) reference = "facture";

        FileChooser choix = new FileChooser();
        choix.setTitle("Exporter la facture en PDF");
        choix.setInitialFileName(reference.replaceAll("[^a-zA-Z0-9._-]", "_") + ".pdf");
        choix.getExtensionFilters().add(new FileChooser.ExtensionFilter("Document PDF (*.pdf)", "*.pdf"));

        Stage fenetre = (Stage) ((Node) event.getSource()).getScene().getWindow();
        File fichier = choix.showSaveDialog(fenetre);
        if (fichier == null) return;

        List<FacturePdfUtil.Ligne> lignes = new ArrayList<>();
        for (LigneFacture ligne : tableFacture.getItems()) {
            lignes.add(new FacturePdfUtil.Ligne(
                    ligne.medicamentProperty().get(),
                    ligne.quantiteProperty().get(),
                    ligne.prixUnitaireProperty().get(),
                    ligne.totalProperty().get()));
        }

        try {
            FacturePdfUtil.exporter(
                    fichier,
                    lblNomPharmacie.getText(),
                    lblAdressePharmacie.getText(),
                    lblTelephonePharmacie.getText(),
                    lblNumeroFacture.getText(),
                    lblNumeroVente.getText(),
                    lblDate.getText(),
                    lblClient.getText(),
                    lblPharmacien.getText(),
                    lblMontantTotal.getText(),
                    lignes);
        } catch (IOException e) {
            AlertUtil.erreur("Impossible d'écrire le fichier PDF.\n\n" + e.getMessage());
            return; // échec : la facture reste "nouvelle"
        }

        marquerEditeeEtActualiser();
        AlertUtil.info("Facture exportée avec succès :\n" + fichier.getAbsolutePath());
    }

    // ---------- Passage nouvelle -> ancienne ----------

    private void marquerEditeeEtActualiser() {
        try {
            Integer idFacture = factureAffichee.getFacture().getIdFacture();
            Integer idVente = factureAffichee.getVente().getIdVente();

            factureService.marquerEditee(idFacture);
            chargerVentes();

            // On suit la facture dans l'onglet "Anciennes" ; la sélection recharge l'aperçu
            // (le libellé de statut est alors mis à jour).
            tabPane.getSelectionModel().select(tabAnciennes);
            anciennes.stream()
                    .filter(v -> v.getIdVente().equals(idVente))
                    .findFirst()
                    .ifPresent(v -> tableAnciennes.getSelectionModel().select(v));
        } catch (Exception e) {
            AlertUtil.erreur("L'édition a réussi mais la facture n'a pas pu être marquée comme éditée : "
                    + e.getMessage());
        }
    }

    @FXML
    private void retourDashboard(ActionEvent event) {
        MainLayoutController.getInstance().naviguerVers("dashboard");
    }

    // ---------- Formatage ----------

    private String formaterDate(java.util.Date date) {
        return date == null ? "-" : new SimpleDateFormat(FORMAT_DATE).format(date);
    }

    private String formaterDateCourte(java.util.Date date) {
        return date == null ? "-" : new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    private String formaterMontant(double montant) {
        return String.format("%.0f F", montant);
    }

    // ---------- Ligne du tableau d'aperçu ----------

    public static class LigneFacture {
        private final SimpleStringProperty medicament;
        private final SimpleStringProperty quantite;
        private final SimpleStringProperty prixUnitaire;
        private final SimpleStringProperty total;

        public LigneFacture(String medicament, int quantite, double prixUnitaire, double total) {
            this.medicament = new SimpleStringProperty(medicament);
            this.quantite = new SimpleStringProperty(String.valueOf(quantite));
            this.prixUnitaire = new SimpleStringProperty(String.format("%.0f F", prixUnitaire));
            this.total = new SimpleStringProperty(String.format("%.0f F", total));
        }

        public SimpleStringProperty medicamentProperty() { return medicament; }
        public SimpleStringProperty quantiteProperty() { return quantite; }
        public SimpleStringProperty prixUnitaireProperty() { return prixUnitaire; }
        public SimpleStringProperty totalProperty() { return total; }
    }
}
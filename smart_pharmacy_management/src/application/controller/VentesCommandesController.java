package application.controller;

import application.model.ResumeCommande;
import application.model.Vente;
import application.service.VentesCommandesService;
import application.util.AlertUtil;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.function.ToDoubleFunction;

public class VentesCommandesController implements Initializable {

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";
    private static final String FILTRE_TOUTES = "Toutes les ventes";
    private static final String FILTRE_COMPTOIR = "Ventes comptoir";
    private static final String FILTRE_COMMANDE = "Ventes sur commande";

    @FXML private Tab tabVentes;
    @FXML private Tab tabEnAttente;
    @FXML private Tab tabConfirmees;
    @FXML private Tab tabRefusees;
    @FXML private Tab tabVendues;

    @FXML private Label labelVentesComptoirNombre;
    @FXML private Label labelVentesComptoirMontant;
    @FXML private Label labelVentesCommandeNombre;
    @FXML private Label labelVentesCommandeMontant;
    @FXML private Label labelEnAttenteNombre;
    @FXML private Label labelEnAttenteMontant;
    @FXML private Label labelConfirmeesNombre;
    @FXML private Label labelConfirmeesMontant;
    @FXML private Label labelRefuseesNombre;
    @FXML private Label labelRefuseesMontant;

    @FXML private Label labelResumeVentes;
    @FXML private Label labelResumeEnAttente;
    @FXML private Label labelResumeConfirmees;
    @FXML private Label labelResumeRefusees;
    @FXML private Label labelResumeVendues;

    @FXML private TextField champRechercheVentes;
    @FXML private TextField champRechercheEnAttente;
    @FXML private TextField champRechercheConfirmees;
    @FXML private TextField champRechercheRefusees;
    @FXML private TextField champRechercheVendues;
    @FXML private ComboBox<String> comboOrigineVente;
    @FXML private TableView<Vente> tableVentes;
    @FXML private TableColumn<Vente, String> colVenteNumero;
    @FXML private TableColumn<Vente, String> colVenteDate;
    @FXML private TableColumn<Vente, String> colVenteClient;
    @FXML private TableColumn<Vente, String> colVentePharmacien;
    @FXML private TableColumn<Vente, String> colVenteOrigine;
    @FXML private TableColumn<Vente, String> colVenteMontant;

    @FXML private TableView<ResumeCommande> tableEnAttente;
    @FXML private TableColumn<ResumeCommande, String> colAttenteNumero;
    @FXML private TableColumn<ResumeCommande, String> colAttenteDate;
    @FXML private TableColumn<ResumeCommande, String> colAttenteClient;
    @FXML private TableColumn<ResumeCommande, Number> colAttenteArticles;
    @FXML private TableColumn<ResumeCommande, String> colAttenteStatut;
    @FXML private TableColumn<ResumeCommande, String> colAttenteMontant;

    @FXML private TableView<ResumeCommande> tableConfirmees;
    @FXML private TableColumn<ResumeCommande, String> colConfirmeeNumero;
    @FXML private TableColumn<ResumeCommande, String> colConfirmeeDate;
    @FXML private TableColumn<ResumeCommande, String> colConfirmeeClient;
    @FXML private TableColumn<ResumeCommande, Number> colConfirmeeArticles;
    @FXML private TableColumn<ResumeCommande, String> colConfirmeeStatut;
    @FXML private TableColumn<ResumeCommande, String> colConfirmeeMontant;

    @FXML private TableView<ResumeCommande> tableRefusees;
    @FXML private TableColumn<ResumeCommande, String> colRefuseeNumero;
    @FXML private TableColumn<ResumeCommande, String> colRefuseeDate;
    @FXML private TableColumn<ResumeCommande, String> colRefuseeClient;
    @FXML private TableColumn<ResumeCommande, Number> colRefuseeArticles;
    @FXML private TableColumn<ResumeCommande, String> colRefuseeStatut;
    @FXML private TableColumn<ResumeCommande, String> colRefuseeMontant;

    @FXML private TableView<ResumeCommande> tableVendues;
    @FXML private TableColumn<ResumeCommande, String> colVendueNumero;
    @FXML private TableColumn<ResumeCommande, String> colVendueDate;
    @FXML private TableColumn<ResumeCommande, String> colVendueClient;
    @FXML private TableColumn<ResumeCommande, Number> colVendueArticles;
    @FXML private TableColumn<ResumeCommande, String> colVendueStatut;
    @FXML private TableColumn<ResumeCommande, String> colVendueMontant;

    private final VentesCommandesService service = new VentesCommandesService();
    private final ObservableList<Vente> ventes = FXCollections.observableArrayList();
    private final FilteredList<Vente> ventesFiltrees = new FilteredList<>(ventes);
    private final ObservableList<ResumeCommande> enAttente = FXCollections.observableArrayList();
    private final ObservableList<ResumeCommande> confirmees = FXCollections.observableArrayList();
    private final ObservableList<ResumeCommande> refusees = FXCollections.observableArrayList();
    private final ObservableList<ResumeCommande> vendues = FXCollections.observableArrayList();
    private final FilteredList<ResumeCommande> enAttenteFiltrees = new FilteredList<>(enAttente, c -> true);
    private final FilteredList<ResumeCommande> confirmeesFiltrees = new FilteredList<>(confirmees, c -> true);
    private final FilteredList<ResumeCommande> refuseesFiltrees = new FilteredList<>(refusees, c -> true);
    private final FilteredList<ResumeCommande> venduesFiltrees = new FilteredList<>(vendues, c -> true);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerFiltreVentes();
        configurerRecherches();
        configurerTableVentes();
        configurerTableCommandes(tableEnAttente, colAttenteNumero, colAttenteDate,
                colAttenteClient, colAttenteArticles, colAttenteStatut, colAttenteMontant,
                enAttenteFiltrees, ResumeCommande::getMontantEnAttente,
                "Aucune commande en attente.");
        configurerTableCommandes(tableConfirmees, colConfirmeeNumero, colConfirmeeDate,
                colConfirmeeClient, colConfirmeeArticles, colConfirmeeStatut, colConfirmeeMontant,
                confirmeesFiltrees, ResumeCommande::getMontantConfirme,
                "Aucune commande confirmée à encaisser.");
        configurerTableCommandes(tableRefusees, colRefuseeNumero, colRefuseeDate,
                colRefuseeClient, colRefuseeArticles, colRefuseeStatut, colRefuseeMontant,
                refuseesFiltrees, ResumeCommande::getMontantRefuseOuAnnule,
                "Aucune commande refusée ou annulée.");
        configurerTableCommandes(tableVendues, colVendueNumero, colVendueDate,
                colVendueClient, colVendueArticles, colVendueStatut, colVendueMontant,
                venduesFiltrees, ResumeCommande::getMontantVendu,
                "Aucune commande vendue.");

        charger();
    }

    private void configurerFiltreVentes() {
        comboOrigineVente.setItems(FXCollections.observableArrayList(
                FILTRE_TOUTES, FILTRE_COMPTOIR, FILTRE_COMMANDE));
        comboOrigineVente.setValue(FILTRE_TOUTES);
        comboOrigineVente.valueProperty().addListener(
                (obs, ancien, nouveau) -> appliquerFiltreVentes());
        appliquerFiltreVentes();
    }

    private void configurerRecherches() {
        champRechercheVentes.textProperty().addListener(
                (obs, ancien, nouveau) -> appliquerFiltreVentes());
        champRechercheEnAttente.textProperty().addListener(
                (obs, ancien, nouveau) -> filtrerCommandes(nouveau, enAttenteFiltrees));
        champRechercheConfirmees.textProperty().addListener(
                (obs, ancien, nouveau) -> filtrerCommandes(nouveau, confirmeesFiltrees));
        champRechercheRefusees.textProperty().addListener(
                (obs, ancien, nouveau) -> filtrerCommandes(nouveau, refuseesFiltrees));
        champRechercheVendues.textProperty().addListener(
                (obs, ancien, nouveau) -> filtrerCommandes(nouveau, venduesFiltrees));
    }

    private void appliquerFiltreVentes() {
        String origine = comboOrigineVente.getValue();
        String texte = normaliser(champRechercheVentes.getText());
        ventesFiltrees.setPredicate(vente -> correspondOrigine(vente, origine)
                && (texte.isEmpty()
                || contient("VT-" + vente.getIdVente(), texte)
                || contient(nomClient(vente), texte)
                || contient(nomPharmacien(vente), texte)
                || contient(vente.getOrigineAffichee(), texte)
                || contient(formaterDate(vente.getDateVente()), texte)));
    }

    private boolean correspondOrigine(Vente vente, String filtre) {
        if (FILTRE_COMPTOIR.equals(filtre)) {
            return !vente.isIssueCommande();
        }
        if (FILTRE_COMMANDE.equals(filtre)) {
            return vente.isIssueCommande();
        }
        return true;
    }

    private void filtrerCommandes(String motCle, FilteredList<ResumeCommande> liste) {
        String filtre = normaliser(motCle);
        liste.setPredicate(commande -> filtre.isEmpty()
                || contient(commande.getNumero(), filtre)
                || contient(nomClient(commande), filtre)
                || contient(commande.getStatutAffiche(), filtre)
                || contient(formaterDate(commande.getDate()), filtre));
    }

    private String normaliser(String motCle) {
        return motCle == null ? "" : motCle.trim().toLowerCase();
    }

    private boolean contient(String valeur, String filtre) {
        return valeur != null && valeur.toLowerCase().contains(filtre);
    }

    private String nomClient(Vente vente) {
        return vente.getClient() == null ? "" : vente.getClient().getNomComplet().trim();
    }

    private String nomClient(ResumeCommande commande) {
        return commande.getClient() == null ? "" : commande.getClient().getNomComplet().trim();
    }

    private void configurerTableVentes() {
        colVenteNumero.setCellValueFactory(data ->
                new SimpleStringProperty("VT-" + data.getValue().getIdVente()));
        colVenteDate.setCellValueFactory(data ->
                new SimpleStringProperty(formaterDate(data.getValue().getDateVente())));
        colVenteClient.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getClient() == null ? "" : data.getValue().getClient().getNomComplet().trim()));
        colVentePharmacien.setCellValueFactory(data -> new SimpleStringProperty(
                nomPharmacien(data.getValue())));
        colVenteOrigine.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getOrigineAffichee()));
        colVenteMontant.setCellValueFactory(data ->
                new SimpleStringProperty(formaterMontant(data.getValue().getMontantTotalVente())));

        tableVentes.setItems(ventesFiltrees);
        tableVentes.setPlaceholder(new Label("Aucune vente enregistrée."));
    }

    private void configurerTableCommandes(TableView<ResumeCommande> table,
                                           TableColumn<ResumeCommande, String> colNumero,
                                           TableColumn<ResumeCommande, String> colDate,
                                           TableColumn<ResumeCommande, String> colClient,
                                           TableColumn<ResumeCommande, Number> colArticles,
                                           TableColumn<ResumeCommande, String> colStatut,
                                           TableColumn<ResumeCommande, String> colMontant,
                                           ObservableList<ResumeCommande> items,
                                           ToDoubleFunction<ResumeCommande> montant,
                                           String placeholder) {
        colNumero.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNumero()));
        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(formaterDate(data.getValue().getDate())));
        colClient.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getClient() == null
                        ? "" : data.getValue().getClient().getNomComplet().trim()));
        colArticles.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(data.getValue().getNombreArticles()));
        colStatut.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatutAffiche()));
        configurerBadgeStatut(colStatut);
        colMontant.setCellValueFactory(data ->
                new SimpleStringProperty(formaterMontant(montant.applyAsDouble(data.getValue()))));

        table.setItems(items);
        table.setPlaceholder(new Label(placeholder));
    }

    private void configurerBadgeStatut(TableColumn<ResumeCommande, String> colonne) {
        colonne.setCellFactory(col -> new TableCell<>() {
            private final Label badge = new Label();
            private final Tooltip detail = new Tooltip();

            {
                badge.getStyleClass().add("badge");
            }

            @Override
            protected void updateItem(String statut, boolean vide) {
                super.updateItem(statut, vide);
                if (vide || statut == null) {
                    setGraphic(null);
                    badge.setTooltip(null);
                    return;
                }
                badge.setText(statut);
                badge.getStyleClass().removeAll(
                        "badge-success", "badge-warning", "badge-info", "badge-danger", "badge-muted");
                badge.getStyleClass().add(switch (statut) {
                    case "Confirmée", "Vendue" -> "badge-success";
                    case "En attente", "Partielle", "Vendue / refusée", "Vendue / annulée",
                            "Refusée / annulée", "Mixte" -> "badge-warning";
                    case "Refusée" -> "badge-danger";
                    case "Annulée" -> "badge-muted";
                    default -> "badge-muted";
                });

                ResumeCommande commande = getTableRow() == null ? null : getTableRow().getItem();
                if (commande == null) {
                    badge.setTooltip(null);
                } else {
                    detail.setText("En attente : " + commande.getLignesEnAttente()
                            + " · Confirmées : " + commande.getLignesConfirmees()
                            + " · Vendues : " + commande.getLignesVendues()
                            + "\nRefusées : " + commande.getLignesRefusees()
                            + " · Annulées : " + commande.getLignesAnnulees());
                    badge.setTooltip(detail);
                }
                setGraphic(badge);
            }
        });
    }

    @FXML
    private void actualiser() {
        charger();
    }

    private void charger() {
        try {
            List<Vente> toutesLesVentes = service.trouverVentes();
            List<ResumeCommande> toutesLesCommandes = service.trouverCommandes();

            ventes.setAll(toutesLesVentes);
            enAttente.setAll(toutesLesCommandes.stream()
                    .filter(ResumeCommande::estEnAttente)
                    .toList());
            confirmees.setAll(toutesLesCommandes.stream()
                    .filter(ResumeCommande::estAEncaisser)
                    .toList());
            refusees.setAll(toutesLesCommandes.stream()
                    .filter(ResumeCommande::estRefuseeOuAnnulee)
                    .toList());
            vendues.setAll(toutesLesCommandes.stream()
                    .filter(ResumeCommande::estVendue)
                    .toList());

            long ventesComptoir = toutesLesVentes.stream()
                    .filter(vente -> !vente.isIssueCommande())
                    .count();
            long ventesCommande = toutesLesVentes.stream()
                    .filter(Vente::isIssueCommande)
                    .count();
            double totalComptoir = toutesLesVentes.stream()
                    .filter(vente -> !vente.isIssueCommande())
                    .mapToDouble(Vente::getMontantTotalVente)
                    .sum();
            double totalCommande = toutesLesVentes.stream()
                    .filter(Vente::isIssueCommande)
                    .mapToDouble(Vente::getMontantTotalVente)
                    .sum();
            double totalVentes = totalComptoir + totalCommande;

            double totalEnAttente = enAttente.stream()
                    .mapToDouble(ResumeCommande::getMontantEnAttente).sum();
            double totalConfirmees = confirmees.stream()
                    .mapToDouble(ResumeCommande::getMontantConfirme).sum();
            double totalRefusees = refusees.stream()
                    .mapToDouble(ResumeCommande::getMontantRefuseOuAnnule).sum();
            double totalVendues = vendues.stream()
                    .mapToDouble(ResumeCommande::getMontantVendu).sum();

            labelVentesComptoirNombre.setText(String.valueOf(ventesComptoir));
            labelVentesComptoirMontant.setText(formaterMontant(totalComptoir));
            labelVentesCommandeNombre.setText(String.valueOf(ventesCommande));
            labelVentesCommandeMontant.setText(formaterMontant(totalCommande));
            labelEnAttenteNombre.setText(String.valueOf(enAttente.size()));
            labelEnAttenteMontant.setText(formaterMontant(totalEnAttente));
            labelConfirmeesNombre.setText(String.valueOf(confirmees.size()));
            labelConfirmeesMontant.setText(formaterMontant(totalConfirmees));
            labelRefuseesNombre.setText(String.valueOf(refusees.size()));
            labelRefuseesMontant.setText(formaterMontant(totalRefusees));

            tabVentes.setText("Ventes (" + toutesLesVentes.size() + ")");
            tabEnAttente.setText("En attente (" + enAttente.size() + ")");
            tabConfirmees.setText("Confirmées à encaisser (" + confirmees.size() + ")");
            tabRefusees.setText("Refusées / annulées (" + refusees.size() + ")");
            tabVendues.setText("Commandes vendues (" + vendues.size() + ")");

            labelResumeVentes.setText(toutesLesVentes.size() + " vente(s) — "
                    + formaterMontant(totalVentes));
            labelResumeEnAttente.setText(enAttente.size() + " commande(s) en attente — "
                    + formaterMontant(totalEnAttente));
            labelResumeConfirmees.setText(confirmees.size() + " commande(s) à encaisser — "
                    + formaterMontant(totalConfirmees));
            labelResumeRefusees.setText(refusees.size() + " commande(s) refusée(s) ou annulée(s) — "
                    + formaterMontant(totalRefusees));
            labelResumeVendues.setText(vendues.size() + " commande(s) vendue(s) — "
                    + formaterMontant(totalVendues));
        } catch (Exception e) {
            AlertUtil.erreur("Impossible de charger les ventes et commandes : " + e.getMessage());
        }
    }

    private String nomPharmacien(Vente vente) {
        if (vente.getPharmacien() == null) {
            return "";
        }
        String prenom = vente.getPharmacien().getPrenom();
        String nom = vente.getPharmacien().getNom();
        return ((prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom)).trim();
    }

    private String formaterDate(java.util.Date date) {
        return date == null ? "—" : new SimpleDateFormat(FORMAT_DATE).format(date);
    }

    private String formaterMontant(double montant) {
        return String.format(Locale.FRENCH, "%,.0f FCFA", montant);
    }
}

package application.controller;

import application.model.CategorieVente;
import application.model.IndicateursVentes;
import application.model.PeriodeStatistique;
import application.model.ProduitAlerte;
import application.model.ProduitVendu;
import application.model.RepartitionVente;
import application.model.ResumeStock;
import application.model.VenteJournaliere;
import application.service.StatistiqueService;
import application.util.AlertUtil;
import application.util.CsvUtil;
import application.util.Log;
import application.util.PharmacyConfig;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class StatistiqueController implements Initializable {

    private static final int LIMITE_TOP = 8;
    private static final int LIMITE_MOINS = 10;
    private static final String PERIODE_DEFAUT = "30 derniers jours";
    private static final String PERIODE_PERSONNALISEE = "Personnalisée";
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_DATE_COURTE = DateTimeFormatter.ofPattern("dd/MM");

    @FXML private ComboBox<String> comboPeriode;
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private Button boutonAppliquer;
    @FXML private Button boutonExporter;
    @FXML private Label labelPeriode;

    @FXML private Label labelCaPeriode;
    @FXML private Label labelDeltaCa;
    @FXML private Label labelVentesPeriode;
    @FXML private Label labelDeltaVentes;
    @FXML private Label labelPanierMoyen;
    @FXML private Label labelDeltaPanier;
    @FXML private Label labelMarge;
    @FXML private Label labelDeltaMarge;

    @FXML private LineChart<String, Number> chartEvolution;
    @FXML private Label etatVideEvolution;
    @FXML private BarChart<String, Number> chartTopVendus;
    @FXML private Label etatVideTopVendus;
    @FXML private BarChart<String, Number> chartVentesCategorie;
    @FXML private Label etatVideCategories;
    @FXML private BarChart<String, Number> chartVentesHeure;
    @FXML private Label etatVideHeures;
    @FXML private BarChart<String, Number> chartVentesJourSemaine;
    @FXML private Label etatVideJours;

    @FXML private TableView<ProduitVendu> tableMoinsVendus;
    @FXML private TableColumn<ProduitVendu, String> colNomProduit;
    @FXML private TableColumn<ProduitVendu, Number> colQuantiteVendue;
    @FXML private TableColumn<ProduitVendu, Number> colMontantVendu;
    @FXML private Label etatVideMoinsVendus;

    @FXML private Label labelValeurStockAchat;
    @FXML private Label labelValeurStockVente;
    @FXML private Label labelStockRuptures;
    @FXML private Label labelStockFaibles;
    @FXML private Label labelStockPerimes;
    @FXML private Label labelStockExpirations;
    @FXML private TableView<ProduitAlerte> tableAlertesStock;
    @FXML private TableColumn<ProduitAlerte, String> colAlerteNom;
    @FXML private TableColumn<ProduitAlerte, Number> colAlerteQuantite;
    @FXML private TableColumn<ProduitAlerte, Number> colAlerteSeuil;
    @FXML private TableColumn<ProduitAlerte, String> colAlerteExpiration;
    @FXML private TableColumn<ProduitAlerte, String> colAlerteJours;
    @FXML private TableColumn<ProduitAlerte, Number> colAlerteValeur;
    @FXML private TableColumn<ProduitAlerte, String> colAlerteStatut;
    @FXML private Label etatVideAlertes;

    private final StatistiqueService statistiqueService = new StatistiqueService();

    private PeriodeStatistique periodeCourante;
    private IndicateursVentes indicateursCourants = new IndicateursVentes(0, 0, 0, 0, 0);
    private IndicateursVentes indicateursPrecedents = new IndicateursVentes(0, 0, 0, 0, 0);
    private List<VenteJournaliere> evolutionCourante = List.of();
    private List<VenteJournaliere> evolutionPrecedente = List.of();
    private List<ProduitVendu> topProduits = List.of();
    private List<ProduitVendu> moinsVendus = List.of();
    private List<CategorieVente> categories = List.of();
    private List<RepartitionVente> ventesParHeure = List.of();
    private List<RepartitionVente> ventesParJourSemaine = List.of();
    private ResumeStock resumeStock;
    private final List<String> blocsEnEchec = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerGraphiques();
        configurerTableMoinsVendus();
        configurerTableAlertes();
        configurerPeriode();
        chargerTout();
    }

    private void configurerPeriode() {
        comboPeriode.getItems().setAll(
                "Aujourd'hui", "7 derniers jours", PERIODE_DEFAUT, "Ce mois", "Cette année", PERIODE_PERSONNALISEE);
        comboPeriode.setValue(PERIODE_DEFAUT);
        dateDebut.setValue(LocalDate.now().minusDays(29));
        dateFin.setValue(LocalDate.now());
        basculerControlesPersonnalises(false);

        comboPeriode.valueProperty().addListener((obs, ancien, nouveau) -> {
            basculerControlesPersonnalises(PERIODE_PERSONNALISEE.equals(nouveau));
            chargerTout();
        });
        boutonAppliquer.setOnAction(e -> chargerTout());
    }

    private void basculerControlesPersonnalises(boolean visible) {
        dateDebut.setVisible(visible);
        dateDebut.setManaged(visible);
        dateFin.setVisible(visible);
        dateFin.setManaged(visible);
        boutonAppliquer.setVisible(visible);
        boutonAppliquer.setManaged(visible);
    }

    private void configurerGraphiques() {
        chartEvolution.setAnimated(false);
        chartEvolution.getXAxis().setAnimated(false);
        chartEvolution.getYAxis().setAnimated(false);
        chartTopVendus.setAnimated(false);
        chartTopVendus.getXAxis().setAnimated(false);
        chartTopVendus.getYAxis().setAnimated(false);
        chartVentesCategorie.setAnimated(false);
        chartVentesCategorie.getXAxis().setAnimated(false);
        chartVentesCategorie.getYAxis().setAnimated(false);
        chartVentesHeure.setAnimated(false);
        chartVentesHeure.getXAxis().setAnimated(false);
        chartVentesHeure.getYAxis().setAnimated(false);
        chartVentesJourSemaine.setAnimated(false);
        chartVentesJourSemaine.getXAxis().setAnimated(false);
        chartVentesJourSemaine.getYAxis().setAnimated(false);
    }

    private void configurerTableMoinsVendus() {
        colNomProduit.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getNom()));
        colQuantiteVendue.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getQuantite()));
        colMontantVendu.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getMontant()));
        colMontantVendu.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Number montant, boolean vide) {
                super.updateItem(montant, vide);
                setText(vide || montant == null ? "" : formaterMontant(montant.doubleValue()));
            }
        });
    }

    private void configurerTableAlertes() {
        colAlerteNom.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().nom()));
        colAlerteQuantite.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().quantite()));
        colAlerteSeuil.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().seuil()));
        colAlerteExpiration.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().expiration() == null ? "—" : formaterDate(data.getValue().expiration())));
        colAlerteJours.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().joursRestants() == null ? "—" : data.getValue().joursRestants() + " j"));
        colAlerteValeur.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().valeurAchat()));
        colAlerteValeur.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Number montant, boolean vide) {
                super.updateItem(montant, vide);
                setText(vide || montant == null ? "" : formaterMontant(montant.doubleValue()));
            }
        });
        colAlerteStatut.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().statut()));
        colAlerteStatut.setCellFactory(colonne -> new TableCell<>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String statut, boolean vide) {
                super.updateItem(statut, vide);
                if (vide || statut == null) {
                    setGraphic(null);
                    return;
                }
                badge.setText(statut);
                badge.getStyleClass().setAll("badge", classeStatutAlerte(statut));
                setGraphic(badge);
            }
        });
    }

    private void chargerTout() {
        PeriodeStatistique periode = determinerPeriode();
        if (periode == null) {
            periodeCourante = null;
            return;
        }

        blocsEnEchec.clear();
        periodeCourante = periode;
        labelPeriode.setText(comboPeriode.getValue() + " — " + periode.libelle()
                + " (" + periode.nombreJours() + " jour(s))");

        chargerIndicateurs(periode);
        chargerEvolution(periode);
        chargerTopProduits(periode);
        chargerCategories(periode);
        chargerRepartitions(periode);
        chargerMoinsVendus(periode);
        chargerStock();
    }

    private PeriodeStatistique determinerPeriode() {
        LocalDate aujourdHui = LocalDate.now();
        String choix = comboPeriode.getValue();
        if (choix == null) choix = PERIODE_DEFAUT;

        return switch (choix) {
            case "Aujourd'hui" -> new PeriodeStatistique(aujourdHui, aujourdHui.plusDays(1));
            case "7 derniers jours" -> new PeriodeStatistique(aujourdHui.minusDays(6), aujourdHui.plusDays(1));
            case PERIODE_DEFAUT -> new PeriodeStatistique(aujourdHui.minusDays(29), aujourdHui.plusDays(1));
            case "Ce mois" -> new PeriodeStatistique(aujourdHui.withDayOfMonth(1), aujourdHui.plusDays(1));
            case "Cette année" -> new PeriodeStatistique(aujourdHui.withDayOfYear(1), aujourdHui.plusDays(1));
            case PERIODE_PERSONNALISEE -> periodePersonnalisee();
            default -> new PeriodeStatistique(aujourdHui.minusDays(29), aujourdHui.plusDays(1));
        };
    }

    private PeriodeStatistique periodePersonnalisee() {
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();
        if (debut == null || fin == null || fin.isBefore(debut)) {
            AlertUtil.avertissement("Sélectionnez une date de début et une date de fin valides.");
            return null;
        }
        return new PeriodeStatistique(debut, fin.plusDays(1));
    }

    private void chargerIndicateurs(PeriodeStatistique periode) {
        try {
            indicateursCourants = statistiqueService.indicateurs(periode);
            indicateursPrecedents = statistiqueService.indicateurs(periode.precedente());

            labelCaPeriode.setText(formaterMontant(indicateursCourants.chiffreAffaires()));
            labelVentesPeriode.setText(String.valueOf(indicateursCourants.nombreVentes()));
            labelPanierMoyen.setText(formaterMontant(indicateursCourants.panierMoyen()));
            labelMarge.setText(formaterMontant(indicateursCourants.marge()));

            afficherVariation(labelDeltaCa,
                    indicateursCourants.chiffreAffaires(), indicateursPrecedents.chiffreAffaires());
            afficherVariation(labelDeltaVentes,
                    indicateursCourants.nombreVentes(), indicateursPrecedents.nombreVentes());
            afficherVariation(labelDeltaPanier,
                    indicateursCourants.panierMoyen(), indicateursPrecedents.panierMoyen());

            String taux = formaterPourcentage(indicateursCourants.tauxMarge());
            labelDeltaMarge.setText("Taux : " + taux + " · "
                    + texteVariation(indicateursCourants.marge(), indicateursPrecedents.marge()));
            labelDeltaMarge.getStyleClass().setAll("kpi-subtitle",
                    classeVariation(indicateursCourants.marge(), indicateursPrecedents.marge()));
        } catch (Exception e) {
            signalerEchec("Indicateurs");
            indicateursCourants = new IndicateursVentes(0, 0, 0, 0, 0);
            indicateursPrecedents = new IndicateursVentes(0, 0, 0, 0, 0);
            Log.erreur("Erreur lors du chargement des indicateurs statistiques", e);
            labelCaPeriode.setText("—");
            labelVentesPeriode.setText("—");
            labelPanierMoyen.setText("—");
            labelMarge.setText("—");
            labelDeltaCa.setText("vs période précédente : —");
            labelDeltaVentes.setText("vs période précédente : —");
            labelDeltaPanier.setText("vs période précédente : —");
            labelDeltaMarge.setText("Taux : —");
            labelDeltaCa.getStyleClass().setAll("kpi-subtitle", "kpi-delta-flat");
            labelDeltaVentes.getStyleClass().setAll("kpi-subtitle", "kpi-delta-flat");
            labelDeltaPanier.getStyleClass().setAll("kpi-subtitle", "kpi-delta-flat");
            labelDeltaMarge.getStyleClass().setAll("kpi-subtitle", "kpi-delta-flat");
        }
    }

    private void afficherVariation(Label etiquette, double courant, double precedent) {
        etiquette.setText(texteVariation(courant, precedent));
        etiquette.getStyleClass().setAll("kpi-subtitle", classeVariation(courant, precedent));
    }

    private String texteVariation(double courant, double precedent) {
        if (precedent == 0d) {
            return "vs période précédente : —";
        }
        double variation = (courant - precedent) / Math.abs(precedent) * 100d;
        String signe = variation > 0d ? "+" : "";
        return String.format(Locale.FRENCH, "vs période précédente : %s%.1f %%", signe, variation);
    }

    private String classeVariation(double courant, double precedent) {
        if (precedent == 0d || courant == precedent) return "kpi-delta-flat";
        return courant > precedent ? "kpi-delta-up" : "kpi-delta-down";
    }

    private void chargerEvolution(PeriodeStatistique periode) {
        try {
            evolutionCourante = statistiqueService.evolutionVentes(periode);
            evolutionPrecedente = statistiqueService.evolutionVentes(periode.precedente());

            XYChart.Series<String, Number> serieCourante = new XYChart.Series<>();
            serieCourante.setName("Période courante");
            XYChart.Series<String, Number> seriePrecedente = new XYChart.Series<>();
            seriePrecedente.setName("Période précédente");

            for (int i = 0; i < evolutionCourante.size(); i++) {
                VenteJournaliere vente = evolutionCourante.get(i);
                String libelle = FORMAT_DATE_COURTE.format(vente.getJour());
                serieCourante.getData().add(
                        new XYChart.Data<>(libelle, vente.getChiffreAffaires()));
                if (i < evolutionPrecedente.size()) {
                    seriePrecedente.getData().add(new XYChart.Data<>(
                            libelle, evolutionPrecedente.get(i).getChiffreAffaires()));
                }
            }

            chartEvolution.getData().setAll(serieCourante, seriePrecedente);
            chartEvolution.getXAxis().setTickLabelRotation(periode.nombreJours() > 31 ? -45 : 0);
            boolean vide = evolutionCourante.stream().allMatch(v -> v.getChiffreAffaires() == 0d)
                    && evolutionPrecedente.stream().allMatch(v -> v.getChiffreAffaires() == 0d);
            afficherEtatVide(etatVideEvolution, vide);
        } catch (Exception e) {
            signalerEchec("Évolution journalière");
            evolutionCourante = List.of();
            evolutionPrecedente = List.of();
            Log.erreur("Erreur lors du chargement de l'évolution du chiffre d'affaires", e);
            chartEvolution.getData().clear();
            afficherEtatVide(etatVideEvolution, true);
        }
    }

    private void chargerTopProduits(PeriodeStatistique periode) {
        try {
            topProduits = statistiqueService.topProduitsVendus(LIMITE_TOP, periode);
            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Quantité vendue");
            for (ProduitVendu produit : topProduits) {
                serie.getData().add(new XYChart.Data<>(produit.getNom(), produit.getQuantite()));
            }
            chartTopVendus.getData().setAll(serie);
            chartTopVendus.getXAxis().setTickLabelRotation(-25);
            afficherEtatVide(etatVideTopVendus, topProduits.isEmpty());
        } catch (Exception e) {
            signalerEchec("Produits les plus vendus");
            topProduits = List.of();
            Log.erreur("Erreur lors du chargement des produits les plus vendus", e);
            chartTopVendus.getData().clear();
            afficherEtatVide(etatVideTopVendus, true);
        }
    }

    private void chargerCategories(PeriodeStatistique periode) {
        try {
            categories = statistiqueService.ventesParCategorie(periode);
            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("CA");
            for (CategorieVente categorie : categories) {
                serie.getData().add(new XYChart.Data<>(categorie.getNom(), categorie.getMontant()));
            }
            chartVentesCategorie.getData().setAll(serie);
            chartVentesCategorie.getXAxis().setTickLabelRotation(-25);
            afficherEtatVide(etatVideCategories, categories.isEmpty());
        } catch (Exception e) {
            signalerEchec("Chiffre d'affaires par catégorie");
            categories = List.of();
            Log.erreur("Erreur lors du chargement du chiffre d'affaires par catégorie", e);
            chartVentesCategorie.getData().clear();
            afficherEtatVide(etatVideCategories, true);
        }
    }

    private void chargerRepartitions(PeriodeStatistique periode) {
        try {
            ventesParHeure = statistiqueService.ventesParHeure(periode);
            XYChart.Series<String, Number> serieHeures = new XYChart.Series<>();
            serieHeures.setName("Ventes");
            for (RepartitionVente heure : ventesParHeure) {
                serieHeures.getData().add(new XYChart.Data<>(heure.libelle(), heure.nombreVentes()));
            }
            chartVentesHeure.getData().setAll(serieHeures);
            afficherEtatVide(etatVideHeures,
                    ventesParHeure.stream().allMatch(v -> v.nombreVentes() == 0));
        } catch (Exception e) {
            signalerEchec("Ventes par heure");
            ventesParHeure = List.of();
            Log.erreur("Erreur lors du chargement des ventes par heure", e);
            chartVentesHeure.getData().clear();
            afficherEtatVide(etatVideHeures, true);
        }

        try {
            ventesParJourSemaine = statistiqueService.ventesParJourSemaine(periode);
            XYChart.Series<String, Number> serieJours = new XYChart.Series<>();
            serieJours.setName("Ventes");
            for (RepartitionVente jour : ventesParJourSemaine) {
                serieJours.getData().add(new XYChart.Data<>(jour.libelle(), jour.nombreVentes()));
            }
            chartVentesJourSemaine.getData().setAll(serieJours);
            afficherEtatVide(etatVideJours,
                    ventesParJourSemaine.stream().allMatch(v -> v.nombreVentes() == 0));
        } catch (Exception e) {
            signalerEchec("Ventes par jour de la semaine");
            ventesParJourSemaine = List.of();
            Log.erreur("Erreur lors du chargement des ventes par jour de la semaine", e);
            chartVentesJourSemaine.getData().clear();
            afficherEtatVide(etatVideJours, true);
        }
    }

    private void chargerMoinsVendus(PeriodeStatistique periode) {
        try {
            moinsVendus = statistiqueService.produitsLesMoinsVendus(LIMITE_MOINS, periode);
            tableMoinsVendus.getItems().setAll(moinsVendus);
            afficherEtatVide(etatVideMoinsVendus, moinsVendus.isEmpty());
        } catch (Exception e) {
            signalerEchec("Produits les moins vendus");
            moinsVendus = List.of();
            Log.erreur("Erreur lors du chargement des produits les moins vendus", e);
            tableMoinsVendus.getItems().clear();
            afficherEtatVide(etatVideMoinsVendus, true);
        }
    }

    private void chargerStock() {
        try {
            resumeStock = statistiqueService.resumeStock();
            labelValeurStockAchat.setText(formaterMontant(resumeStock.valeurAchat()));
            labelValeurStockVente.setText(formaterMontant(resumeStock.valeurVente()));
            labelStockRuptures.setText(String.valueOf(resumeStock.ruptures()));
            labelStockFaibles.setText(String.valueOf(resumeStock.stockFaible()));
            labelStockPerimes.setText(String.valueOf(resumeStock.perimes()));
            labelStockExpirations.setText(String.valueOf(resumeStock.expirations30()));
            tableAlertesStock.getItems().setAll(resumeStock.alertes());
            afficherEtatVide(etatVideAlertes, resumeStock.alertes().isEmpty());
        } catch (Exception e) {
            signalerEchec("Stock et alertes de stock");
            resumeStock = null;
            Log.erreur("Erreur lors du chargement du résumé du stock", e);
            labelValeurStockAchat.setText("—");
            labelValeurStockVente.setText("—");
            labelStockRuptures.setText("—");
            labelStockFaibles.setText("—");
            labelStockPerimes.setText("—");
            labelStockExpirations.setText("—");
            tableAlertesStock.getItems().clear();
            afficherEtatVide(etatVideAlertes, true);
        }
    }

    @FXML
    private void actualiser() {
        chargerTout();
    }

    @FXML
    private void exporterCsv() {
        // Recharger juste avant l'export : le fichier reflète la base au moment de l'export.
        chargerTout();
        if (periodeCourante == null) return;

        if (!blocsEnEchec.isEmpty() && !AlertUtil.confirmer(messageBlocsEnEchec(blocsEnEchec))) {
            return;
        }

        FileChooser choix = new FileChooser();
        choix.setTitle("Exporter les statistiques");
        choix.setInitialFileName("statistiques_"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv");
        choix.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier CSV (*.csv)", "*.csv"));

        Window fenetre = boutonExporter.getScene() == null ? null : boutonExporter.getScene().getWindow();
        File fichier = choix.showSaveDialog(fenetre);
        if (fichier == null) return;
        if (!fichier.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            fichier = new File(fichier.getAbsolutePath() + ".csv");
        }

        try {
            CsvUtil.ecrire(fichier.toPath(), construireLignesCsv());
            AlertUtil.info("Statistiques exportées :\n" + fichier.getAbsolutePath());
        } catch (IOException e) {
            Log.erreur("Erreur lors de l'export CSV des statistiques", e);
            AlertUtil.erreur("Impossible d'exporter le fichier : " + e.getMessage());
        }
    }

    private List<String[]> construireLignesCsv() {
        List<String[]> lignes = new ArrayList<>();
        lignes.add(new String[]{"Statistiques - " + PharmacyConfig.getNom()});
        lignes.add(new String[]{"Période", periodeCourante.libelle()});
        lignes.add(new String[]{"Nombre de jours", String.valueOf(periodeCourante.nombreJours())});
        lignes.add(new String[]{"Généré le", LocalDate.now().format(FORMAT_DATE)});
        lignes.add(new String[]{});

        lignes.add(new String[]{"Indicateur", "Période courante", "Période précédente"});
        lignes.add(new String[]{"Chiffre d'affaires (FCFA)",
                montantCsv(indicateursCourants.chiffreAffaires()),
                montantCsv(indicateursPrecedents.chiffreAffaires())});
        lignes.add(new String[]{"Nombre de ventes",
                String.valueOf(indicateursCourants.nombreVentes()),
                String.valueOf(indicateursPrecedents.nombreVentes())});
        lignes.add(new String[]{"Panier moyen (FCFA)",
                montantCsv(indicateursCourants.panierMoyen()),
                montantCsv(indicateursPrecedents.panierMoyen())});
        lignes.add(new String[]{"Marge estimée (FCFA)",
                montantCsv(indicateursCourants.marge()),
                montantCsv(indicateursPrecedents.marge())});
        lignes.add(new String[]{"Taux de marge (%)",
                montantCsv(indicateursCourants.tauxMarge()),
                montantCsv(indicateursPrecedents.tauxMarge())});
        lignes.add(new String[]{});

        lignes.add(new String[]{"Évolution journalière"});
        lignes.add(new String[]{"Date", "Nombre de ventes", "Chiffre d'affaires (FCFA)"});
        for (VenteJournaliere vente : evolutionCourante) {
            lignes.add(new String[]{
                    formaterDate(vente.getJour()),
                    String.valueOf(vente.getNombreVentes()),
                    montantCsv(vente.getChiffreAffaires())});
        }
        lignes.add(new String[]{});

        lignes.add(new String[]{"Ventes par heure"});
        lignes.add(new String[]{"Heure", "Nombre de ventes", "Chiffre d'affaires (FCFA)"});
        for (RepartitionVente heure : ventesParHeure) {
            lignes.add(new String[]{heure.libelle(),
                    String.valueOf(heure.nombreVentes()), montantCsv(heure.montant())});
        }
        lignes.add(new String[]{});

        lignes.add(new String[]{"Ventes par jour de la semaine"});
        lignes.add(new String[]{"Jour", "Nombre de ventes", "Chiffre d'affaires (FCFA)"});
        for (RepartitionVente jour : ventesParJourSemaine) {
            lignes.add(new String[]{jour.libelle(),
                    String.valueOf(jour.nombreVentes()), montantCsv(jour.montant())});
        }
        lignes.add(new String[]{});

        lignes.add(new String[]{"Produits les plus vendus"});
        lignes.add(new String[]{"Rang", "Médicament", "Quantité vendue", "Chiffre d'affaires (FCFA)"});
        for (int i = 0; i < topProduits.size(); i++) {
            ProduitVendu produit = topProduits.get(i);
            lignes.add(new String[]{String.valueOf(i + 1), produit.getNom(),
                    String.valueOf(produit.getQuantite()), montantCsv(produit.getMontant())});
        }
        lignes.add(new String[]{});

        lignes.add(new String[]{"Chiffre d'affaires par catégorie"});
        lignes.add(new String[]{"Catégorie", "Quantité vendue", "Chiffre d'affaires (FCFA)"});
        for (CategorieVente categorie : categories) {
            lignes.add(new String[]{categorie.getNom(),
                    String.valueOf(categorie.getQuantite()), montantCsv(categorie.getMontant())});
        }
        lignes.add(new String[]{});

        lignes.add(new String[]{"Produits les moins vendus"});
        lignes.add(new String[]{"Médicament", "Quantité vendue", "Chiffre d'affaires (FCFA)"});
        for (ProduitVendu produit : moinsVendus) {
            lignes.add(new String[]{produit.getNom(),
                    String.valueOf(produit.getQuantite()), montantCsv(produit.getMontant())});
        }
        lignes.add(new String[]{});

        if (resumeStock != null) {
            lignes.add(new String[]{"Stock"});
            lignes.add(new String[]{"Valeur au prix d'achat (FCFA)", montantCsv(resumeStock.valeurAchat())});
            lignes.add(new String[]{"Valeur potentielle à la vente (FCFA)", montantCsv(resumeStock.valeurVente())});
            lignes.add(new String[]{"Nombre de produits", String.valueOf(resumeStock.nombreProduits())});
            lignes.add(new String[]{"Ruptures", String.valueOf(resumeStock.ruptures())});
            lignes.add(new String[]{"Stocks faibles", String.valueOf(resumeStock.stockFaible())});
            lignes.add(new String[]{"Périmés", String.valueOf(resumeStock.perimes())});
            lignes.add(new String[]{"Expirent sous 30 jours", String.valueOf(resumeStock.expirations30())});
            lignes.add(new String[]{"Expirent sous 60 jours", String.valueOf(resumeStock.expirations60())});
            lignes.add(new String[]{"Expirent sous 90 jours", String.valueOf(resumeStock.expirations90())});
            lignes.add(new String[]{"Valeur des périmés (FCFA)", montantCsv(resumeStock.valeurPerimes())});
            lignes.add(new String[]{"Valeur à risque sous 30 jours (FCFA)", montantCsv(resumeStock.valeurExpirations30())});
            lignes.add(new String[]{});

            lignes.add(new String[]{"Alertes de stock"});
            lignes.add(new String[]{"Médicament", "Stock", "Seuil", "Expiration",
                    "Jours restants", "Valeur d'achat (FCFA)", "Statut"});
            for (ProduitAlerte alerte : resumeStock.alertes()) {
                lignes.add(new String[]{alerte.nom(), String.valueOf(alerte.quantite()),
                        String.valueOf(alerte.seuil()),
                        alerte.expiration() == null ? "" : formaterDate(alerte.expiration()),
                        alerte.joursRestants() == null ? "" : String.valueOf(alerte.joursRestants()),
                        montantCsv(alerte.valeurAchat()), alerte.statut()});
            }
        }

        return lignes;
    }

    private void afficherEtatVide(Label etiquette, boolean vide) {
        etiquette.setVisible(vide);
        etiquette.setManaged(vide);
    }

    private String classeStatutAlerte(String statut) {
        return switch (statut) {
            case "Rupture", "Périmé" -> "badge-danger";
            case "Expire < 30 j", "Stock faible" -> "badge-warning";
            case "Expire < 90 j" -> "badge-info";
            default -> "badge-muted";
        };
    }

    private String formaterMontant(double montant) {
        return String.format(Locale.FRENCH, "%,.0f FCFA", montant);
    }

    private void signalerEchec(String bloc) {
        if (!blocsEnEchec.contains(bloc)) {
            blocsEnEchec.add(bloc);
        }
    }

    static String messageBlocsEnEchec(List<String> blocs) {
        StringBuilder message = new StringBuilder("Certaines données n'ont pas pu être chargées :");
        for (String bloc : blocs) {
            message.append("\n- ").append(bloc);
        }
        message.append("\n\nExporter quand même un fichier incomplet ?");
        return message.toString();
    }

    static String montantCsv(double montant) {
        return CsvUtil.nombre(montant);
    }

    private String formaterPourcentage(double valeur) {
        return String.format(Locale.FRENCH, "%.1f %%", valeur);
    }

    private String formaterDate(LocalDate date) {
        return FORMAT_DATE.format(date);
    }
}

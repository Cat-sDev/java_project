package application.controller;

import application.model.CategorieVente;
import application.model.ProduitVendu;
import application.service.StatistiqueService;
import application.util.Log;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class StatistiqueController implements Initializable {

    private static final int LIMITE_TOP = 5;
    private static final int LIMITE_MOINS = 10;

    @FXML private Label labelCaJour;
    @FXML private Label labelCaSemaine;
    @FXML private Label labelCaMois;
    @FXML private Label labelVentesJour;
    @FXML private Label labelVentesSemaine;
    @FXML private Label labelVentesMois;
    @FXML private BarChart<String, Number> chartTopVendus;
    @FXML private BarChart<String, Number> chartVentesCategorie;
    @FXML private ComboBox<String> comboPeriodeTop;
    @FXML private TableView<ProduitVendu> tableMoinsVendus;
    @FXML private TableColumn<ProduitVendu, String> colNomProduit;
    @FXML private TableColumn<ProduitVendu, Number> colQuantiteVendue;
    @FXML private TableColumn<ProduitVendu, Number> colMontantVendu;
    @FXML private Label etatVideTopVendus;
    @FXML private Label etatVideCategories;
    @FXML private Label etatVideMoinsVendus;

    private final StatistiqueService statistiqueService = new StatistiqueService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        chargerIndicateurs();
        configurerTableMoinsVendus();

        comboPeriodeTop.getItems().setAll("Tout", "7 derniers jours", "30 derniers jours");
        comboPeriodeTop.setValue("Tout");
        comboPeriodeTop.valueProperty().addListener((o, a, b) -> rechargerTopVendus());

        rechargerTopVendus();
        rechargerVentesParCategorie();
        rechargerMoinsVendus();
    }

    private void chargerIndicateurs() {
        // Chaque indicateur est isolé : un échec sur l'un d'eux ne doit pas
        // laisser les autres à « — » ni faire tomber toute la page.
        try {
            labelCaJour.setText(formaterMontant(statistiqueService.chiffreAffairesDuJour()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du calcul du chiffre d'affaires du jour", e);
            labelCaJour.setText("—");
        }
        try {
            labelCaSemaine.setText(formaterMontant(statistiqueService.chiffreAffairesSemaine()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du calcul du chiffre d'affaires de la semaine", e);
            labelCaSemaine.setText("—");
        }
        try {
            labelCaMois.setText(formaterMontant(statistiqueService.chiffreAffairesMois()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du calcul du chiffre d'affaires du mois", e);
            labelCaMois.setText("—");
        }
        try {
            labelVentesJour.setText(String.valueOf(statistiqueService.nombreVentesDuJour()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du comptage des ventes du jour", e);
            labelVentesJour.setText("—");
        }
        try {
            labelVentesSemaine.setText(String.valueOf(statistiqueService.nombreVentesSemaine()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du comptage des ventes de la semaine", e);
            labelVentesSemaine.setText("—");
        }
        try {
            labelVentesMois.setText(String.valueOf(statistiqueService.nombreVentesMois()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du comptage des ventes du mois", e);
            labelVentesMois.setText("—");
        }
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

    private void rechargerTopVendus() {
        try {
            List<ProduitVendu> produits = switch (comboPeriodeTop.getValue()) {
                case "7 derniers jours" -> statistiqueService.topProduitsVendus(LIMITE_TOP, 7);
                case "30 derniers jours" -> statistiqueService.topProduitsVendus(LIMITE_TOP, 30);
                default -> statistiqueService.topProduitsVendus(LIMITE_TOP);
            };

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Quantité vendue");
            for (ProduitVendu produit : produits) {
                serie.getData().add(new XYChart.Data<>(produit.getNom(), produit.getQuantite()));
            }
            chartTopVendus.setAnimated(false);
            chartTopVendus.getXAxis().setAnimated(false);
            chartTopVendus.getYAxis().setAnimated(false);
            chartTopVendus.getData().setAll(serie);
            afficherEtatVide(etatVideTopVendus, produits.isEmpty());
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement des produits les plus vendus", e);
            chartTopVendus.getData().clear();
            afficherEtatVide(etatVideTopVendus, true);
        }
    }

    private void rechargerVentesParCategorie() {
        try {
            List<CategorieVente> categories = statistiqueService.ventesParCategorie();
            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("CA");
            for (CategorieVente categorie : categories) {
                serie.getData().add(new XYChart.Data<>(categorie.getNom(), categorie.getMontant()));
            }
            chartVentesCategorie.setAnimated(false);
            chartVentesCategorie.getXAxis().setAnimated(false);
            chartVentesCategorie.getYAxis().setAnimated(false);
            chartVentesCategorie.getData().setAll(serie);
            afficherEtatVide(etatVideCategories, categories.isEmpty());
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement du chiffre d'affaires par catégorie", e);
            chartVentesCategorie.getData().clear();
            afficherEtatVide(etatVideCategories, true);
        }
    }

    private void rechargerMoinsVendus() {
        try {
            List<ProduitVendu> produits = statistiqueService.produitsLesMoinsVendus(LIMITE_MOINS);
            tableMoinsVendus.getItems().setAll(produits);
            afficherEtatVide(etatVideMoinsVendus, produits.isEmpty());
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement des produits les moins vendus", e);
            tableMoinsVendus.getItems().clear();
            afficherEtatVide(etatVideMoinsVendus, true);
        }
    }

    private void afficherEtatVide(Label etiquette, boolean vide) {
        etiquette.setVisible(vide);
        etiquette.setManaged(vide);
    }

    private String formaterMontant(double montant) {
        return String.format(Locale.FRENCH, "%,.0f FCFA", montant);
    }
}

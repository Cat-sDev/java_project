package application.controller;

import application.model.CategorieVente;
import application.model.Medicament;
import application.model.ProduitVendu;
import application.model.Stock;
import application.model.VenteJournaliere;
import application.service.MedicamentService;
import application.service.StatistiqueService;
import application.service.StockService;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Stream;

public class DashboardController implements Initializable {

    @FXML private Label labelDate;
    @FXML private Label labelAlertes;
    @FXML private Label labelVentesJour;
    @FXML private Label labelChiffreAffaires;
    @FXML private Label labelNombreMedicaments;
    @FXML private Label labelNombreClients;
    @FXML private BarChart<String, Number> chartVentes;
    @FXML private BarChart<String, Number> chartTopVendus;
    @FXML private BarChart<String, Number> chartVentesCategorie;
    @FXML private VBox conteneurAlertesStock;

    private final MedicamentService medicamentService = new MedicamentService();
    private final StockService stockService = new StockService();
    private final StatistiqueService statistiqueService = new StatistiqueService();

    private static final int JOURS_AFFICHES = 7;
    private static final DateTimeFormatter LIBELLE_JOUR = DateTimeFormatter.ofPattern("EEE", Locale.FRENCH);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        afficherDate();
        afficherNombreMedicaments();
        afficherAlertesStock();
        afficherStatistiquesVentes();
    }

    private void afficherDate() {
        String date = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH)
                + " " + LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH));
        labelDate.setText(date.substring(0, 1).toUpperCase() + date.substring(1));
    }

    // Donnée réelle : MedicamentService existe déjà (Membre 1).
    private void afficherNombreMedicaments() {
        int total = medicamentService.trouverTous().size();
        labelNombreMedicaments.setText(String.valueOf(total));
    }

    // Donnée réelle : StockService existe déjà (Membre 2).
    private void afficherAlertesStock() {
        List<Stock> ruptures = stockService.trouverEnRupture();
        List<Stock> stockFaible = stockService.trouverStockFaible();
        List<Medicament> expires = medicamentService.trouverExpires();
        // "Proches" = dans les 30 jours, sans compter les déjà expirés (évite le double comptage).
        List<Medicament> proches = medicamentService.trouverExpirationProche().stream()
                .filter(m -> !medicamentService.estExpire(m)).toList();

        int totalAlertes = ruptures.size() + stockFaible.size() + expires.size() + proches.size();
        labelAlertes.setText(totalAlertes > 0
                ? totalAlertes + " alerte(s) à traiter."
                : "Aucune alerte pour le moment.");

        conteneurAlertesStock.getChildren().clear();
        Stream.concat(ruptures.stream(), stockFaible.stream()).forEach(stock -> {
            String texte = stock.getQuantiteStockDisponible() == 0
                    ? "Rupture"
                    : stock.getQuantiteStockDisponible() + " restant(s)";
            String couleur = stock.getQuantiteStockDisponible() == 0 ? "red" : "orange";

            Label nom = new Label(stock.getMedicament().getNomMedicament());
            HBox.setHgrow(nom, javafx.scene.layout.Priority.ALWAYS);
            Label statut = new Label(texte);
            statut.setStyle("-fx-text-fill: " + couleur + "; -fx-font-weight: bold;");

            conteneurAlertesStock.getChildren().add(new HBox(10, nom, statut));
        });

        Stream.concat(expires.stream(), proches.stream()).forEach(medicament -> {
            boolean expire = medicamentService.estExpire(medicament);
            Label nom = new Label(medicament.getNomMedicament());
            HBox.setHgrow(nom, javafx.scene.layout.Priority.ALWAYS);
            Label statut = new Label(expire ? "Expiré" : "Expire < 30 j");
            statut.setStyle("-fx-text-fill: " + (expire ? "red" : "orange") + "; -fx-font-weight: bold;");

            conteneurAlertesStock.getChildren().add(new HBox(10, nom, statut));
        });
    }


    // Données réelles : StatistiqueService agrège VENTE et CLIENT.
    private void afficherStatistiquesVentes() {
        labelVentesJour.setText(String.valueOf(statistiqueService.nombreVentesDuJour()));
        labelChiffreAffaires.setText(formaterMontant(statistiqueService.chiffreAffairesDuJour()));
        labelNombreClients.setText(String.valueOf(statistiqueService.nombreClients()));

        List<VenteJournaliere> serie = statistiqueService.evolutionVentes(JOURS_AFFICHES);
        XYChart.Series<String, Number> ventes = new XYChart.Series<>();
        ventes.setName("Ventes");
        for (VenteJournaliere jour : serie) {
            ventes.getData().add(new XYChart.Data<>(
                    jour.getJour().format(LIBELLE_JOUR), jour.getNombreVentes()));
        }
        // Les libellés d'axe sont déjà déclarés dans dashboard.fxml.
        initialiserBarres(chartVentes, ventes);

        XYChart.Series<String, Number> top = new XYChart.Series<>();
        top.setName("Quantité vendue");
        for (ProduitVendu produit : statistiqueService.topProduitsVendus(5)) {
            top.getData().add(new XYChart.Data<>(produit.getNom(), produit.getQuantite()));
        }
        initialiserBarres(chartTopVendus, top);

        XYChart.Series<String, Number> parCategorie = new XYChart.Series<>();
        parCategorie.setName("CA");
        for (CategorieVente categorie : statistiqueService.ventesParCategorie()) {
            parCategorie.getData().add(new XYChart.Data<>(categorie.getNom(), categorie.getMontant()));
        }
        initialiserBarres(chartVentesCategorie, parCategorie);
    }

    private void initialiserBarres(BarChart<String, Number> chart, XYChart.Series<String, Number> serie) {
        chart.setAnimated(false);
        chart.getXAxis().setAnimated(false);
        chart.getYAxis().setAnimated(false);
        chart.getData().setAll(serie);
    }

    private String formaterMontant(double montant) {
        return String.format(Locale.FRENCH, "%,.0f €", montant);
    }
}

package application.controller;

import application.model.CategorieVente;
import application.model.ProduitVendu;
import application.model.VenteJournaliere;
import application.service.AlerteService;
import application.service.MedicamentService;
import application.service.StatistiqueService;
import application.util.AccessControl;
import application.util.Log;
import application.util.Permission;
import application.util.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Hyperlink;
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

public class DashboardController implements Initializable {

    @FXML private Label labelDate;
    @FXML private HBox bandeauAlertes;
    @FXML private Label badgeAlertes;
    @FXML private Label labelAlertes;
    @FXML private Label labelVentesJour;
    @FXML private Label labelChiffreAffaires;
    @FXML private Label labelNombreMedicaments;
    @FXML private Label labelNombreClients;
    @FXML private BarChart<String, Number> chartVentes;
    @FXML private BarChart<String, Number> chartTopVendus;
    @FXML private BarChart<String, Number> chartVentesCategorie;
    @FXML private VBox conteneurAlertesStock;
    @FXML private Label labelNbAlertesStock;
    @FXML private Label labelAutresAlertes;
    @FXML private Hyperlink lienStock;
    @FXML private Label etatVideVentes;
    @FXML private Label etatVideTopVendus;
    @FXML private Label etatVideCategories;



    private final MedicamentService medicamentService = new MedicamentService();
    private final StatistiqueService statistiqueService = new StatistiqueService();
    private final AlerteService alerteService = new AlerteService();

    private static final int ALERTES_AFFICHEES = 8;
    private static final int JOURS_AFFICHES = 7;
    private static final DateTimeFormatter LIBELLE_JOUR = DateTimeFormatter.ofPattern("EEE", Locale.FRENCH);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Le lien vers la gestion du stock n'est proposé qu'aux rôles qui y ont
        // accès : la page stock est réservée au pharmacien.
        boolean accesStock = AccessControl.possede(SessionManager.getUtilisateurConnecte(), Permission.GERER_STOCK);
        lienStock.setVisible(accesStock);
        lienStock.setManaged(accesStock);

        actualiser();
    }

    @FXML
    private void actualiser() {
        afficherDate();
        chargerNombreMedicaments();
        chargerAlertesStock();
        chargerStatistiquesVentes();
    }

    private void afficherDate() {
        String date = LocalDate.now().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.FRENCH)
                + " " + LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRENCH));
        labelDate.setText(date.substring(0, 1).toUpperCase() + date.substring(1));
    }

    private void chargerNombreMedicaments() {
        try {
            // COUNT en base : charger tout le catalogue pour le compter était inutile.
            labelNombreMedicaments.setText(String.valueOf(medicamentService.compter()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du comptage des médicaments", e);
            labelNombreMedicaments.setText("—");
        }
    }

    private void chargerAlertesStock() {
        try {
            AlerteService.Resume resume = alerteService.resume();

            conteneurAlertesStock.getChildren().clear();

            resume.ruptures().forEach(stock -> ajouterAlerteStock(
                    stock.getMedicament().getNomMedicament(), "Rupture", "red"));
            resume.expires().forEach(medicament -> ajouterAlerteStock(
                    medicament.getNomMedicament(), "Expiré", "red"));
            resume.stockFaible().forEach(stock -> ajouterAlerteStock(
                    stock.getMedicament().getNomMedicament(),
                    stock.getQuantiteStockDisponible() + " restant(s)", "orange"));
            resume.expirationProche().forEach(medicament -> ajouterAlerteStock(
                    medicament.getNomMedicament(), "Expire < 30 j", "orange"));

            int total = resume.total();
            labelNbAlertesStock.setText(String.valueOf(total));
            int masquees = Math.max(0, total - ALERTES_AFFICHEES);
            while (conteneurAlertesStock.getChildren().size() > ALERTES_AFFICHEES) {
                conteneurAlertesStock.getChildren().remove(conteneurAlertesStock.getChildren().size() - 1);
            }
            labelAutresAlertes.setVisible(masquees > 0);
            labelAutresAlertes.setManaged(masquees > 0);
            labelAutresAlertes.setText(masquees > 0 ? masquees + " autre(s) alerte(s) non affichée(s)." : "");

            if (total == 0) {
                appliquerGraviteBandeau(AlerteService.Gravite.AUCUNE);
                badgeAlertes.setText("✅");
                labelAlertes.setText("Aucune alerte pour le moment.");
            } else {
                appliquerGraviteBandeau(resume.gravite());
                badgeAlertes.setText(resume.gravite() == AlerteService.Gravite.CRITIQUE ? "🚨" : "⚠️");
                labelAlertes.setText(resume.totalRuptures() + " en rupture, "
                        + resume.totalStockFaible() + " en stock faible, "
                        + resume.totalExpires() + " périmé(s), "
                        + resume.totalExpirationProche() + " proche(s) de l'expiration.");
            }
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement des alertes de stock", e);
            afficherErreur("Impossible de charger les données du tableau de bord : " + e.getMessage());
        }
    }

    private void ajouterAlerteStock(String nomMedicament, String statut, String couleur) {
        Label nom = new Label(nomMedicament);
        HBox.setHgrow(nom, javafx.scene.layout.Priority.ALWAYS);
        Label etat = new Label(statut);
        etat.setStyle("-fx-text-fill: " + couleur + "; -fx-font-weight: bold;");
        conteneurAlertesStock.getChildren().add(new HBox(10, nom, etat));
    }

    private void appliquerGraviteBandeau(AlerteService.Gravite gravite) {
        bandeauAlertes.getStyleClass().removeAll(
                "alert-banner-ok", "alert-banner-warning", "alert-banner-danger");
        String classe = switch (gravite) {
            case AUCUNE -> "alert-banner-ok";
            case ATTENTION -> "alert-banner-warning";
            case CRITIQUE -> "alert-banner-danger";
        };
        bandeauAlertes.getStyleClass().add(classe);
    }

    private void afficherErreur(String message) {
        bandeauAlertes.getStyleClass().removeAll(
                "alert-banner-ok", "alert-banner-warning", "alert-banner-danger");
        bandeauAlertes.getStyleClass().add("alert-banner-danger");
        badgeAlertes.setText("🚨");
        labelAlertes.setText(message);
    }

    private void chargerStatistiquesVentes() {
        try {
            labelVentesJour.setText(String.valueOf(statistiqueService.nombreVentesDuJour()));
            labelChiffreAffaires.setText(formaterMontant(statistiqueService.chiffreAffairesDuJour()));
            // « Clients actifs » : ceux qui ont effectivement acheté.
            labelNombreClients.setText(String.valueOf(statistiqueService.nombreClientsActifs()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement des indicateurs de ventes", e);
            labelVentesJour.setText("—");
            labelChiffreAffaires.setText("—");
            labelNombreClients.setText("—");
        }

        chargerEvolutionVentes();
        chargerTopVendus();
        chargerVentesParCategorie();
    }

    private void chargerEvolutionVentes() {
        try {
            List<VenteJournaliere> serie = statistiqueService.evolutionVentes(JOURS_AFFICHES);
            XYChart.Series<String, Number> ventes = new XYChart.Series<>();
            ventes.setName("Ventes");
            for (VenteJournaliere jour : serie) {
                ventes.getData().add(new XYChart.Data<>(
                        jour.getJour().format(LIBELLE_JOUR), jour.getNombreVentes()));
            }
            initialiserBarres(chartVentes, ventes);
            afficherEtatVide(etatVideVentes, serie.isEmpty());
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement de l'évolution des ventes", e);
            chartVentes.getData().clear();
            afficherEtatVide(etatVideVentes, true);
        }
    }

    private void chargerTopVendus() {
        try {
            List<ProduitVendu> produits = statistiqueService.topProduitsVendus(5);
            XYChart.Series<String, Number> top = new XYChart.Series<>();
            top.setName("Quantité vendue");
            for (ProduitVendu produit : produits) {
                top.getData().add(new XYChart.Data<>(produit.getNom(), produit.getQuantite()));
            }
            initialiserBarres(chartTopVendus, top);
            afficherEtatVide(etatVideTopVendus, produits.isEmpty());
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement des produits les plus vendus", e);
            chartTopVendus.getData().clear();
            afficherEtatVide(etatVideTopVendus, true);
        }
    }

    private void chargerVentesParCategorie() {
        try {
            List<CategorieVente> categories = statistiqueService.ventesParCategorie();
            XYChart.Series<String, Number> parCategorie = new XYChart.Series<>();
            parCategorie.setName("CA");
            for (CategorieVente categorie : categories) {
                parCategorie.getData().add(new XYChart.Data<>(categorie.getNom(), categorie.getMontant()));
            }
            initialiserBarres(chartVentesCategorie, parCategorie);
            afficherEtatVide(etatVideCategories, categories.isEmpty());
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement du chiffre d'affaires par catégorie", e);
            chartVentesCategorie.getData().clear();
            afficherEtatVide(etatVideCategories, true);
        }
    }

    @FXML
    private void voirStock() {
        try {
            AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_STOCK);
            MainLayoutController layout = MainLayoutController.getInstance();
            if (layout != null) {
                layout.naviguerVers("stock");
            }
        } catch (Exception e) {
            Log.erreur("Accès au stock refusé", e);
        }
    }

    private void afficherEtatVide(Label etiquette, boolean vide) {
        etiquette.setVisible(vide);
        etiquette.setManaged(vide);
    }

    private void initialiserBarres(BarChart<String, Number> chart, XYChart.Series<String, Number> serie) {
        chart.setAnimated(false);
        chart.getXAxis().setAnimated(false);
        chart.getYAxis().setAnimated(false);
        chart.getData().setAll(serie);
    }

    private String formaterMontant(double montant) {
        return String.format(Locale.FRENCH, "%,.0f FCFA", montant);
    }
}

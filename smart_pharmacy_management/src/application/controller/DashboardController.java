package application.controller;

import application.model.CategorieVente;
import application.model.ProduitVendu;
import application.model.Utilisateur;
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
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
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
    @FXML private ToggleGroup groupePeriode;
    @FXML private ToggleButton periode7;
    @FXML private ToggleButton periode30;
    @FXML private ToggleButton periode90;
    @FXML private HBox bandeauAlertes;
    @FXML private Label badgeAlertes;
    @FXML private Label labelAlertes;
    @FXML private HBox carteVentes;
    @FXML private HBox carteChiffreAffaires;
    @FXML private HBox carteMedicaments;
    @FXML private HBox carteClients;
    @FXML private Label captionVentes;
    @FXML private Label labelVentesJour;
    @FXML private Label sousTitreVentes;
    @FXML private Label captionChiffreAffaires;
    @FXML private Label labelChiffreAffaires;
    @FXML private Label sousTitreChiffreAffaires;
    @FXML private Label labelNombreMedicaments;
    @FXML private Label labelNombreClients;
    @FXML private Label titreEvolution;
    @FXML private Label titreTopVendus;
    @FXML private Label titreCategories;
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
    private static final DateTimeFormatter LIBELLE_JOUR = DateTimeFormatter.ofPattern("EEE", Locale.FRENCH);
    private static final DateTimeFormatter LIBELLE_JOUR_COURT = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DATE_COMPLETE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int periodeJours = 7;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Le lien vers la gestion du stock n'est proposé qu'aux rôles qui y ont
        // accès : la page stock est réservée au pharmacien.
        boolean accesStock = AccessControl.possede(SessionManager.getUtilisateurConnecte(), Permission.GERER_STOCK);
        lienStock.setVisible(accesStock);
        lienStock.setManaged(accesStock);

        configurerPeriodes();
        configurerNavigationCartes();

        actualiser();
    }

    private void configurerPeriodes() {
        periode7.setUserData(7);
        periode30.setUserData(30);
        periode90.setUserData(90);

        Toggle selection = groupePeriode.getSelectedToggle();
        if (selection == null) {
            periode7.setSelected(true);
            selection = periode7;
        }
        periodeJours = (Integer) selection.getUserData();

        groupePeriode.selectedToggleProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau == null) {
                if (ancien != null) {
                    ancien.setSelected(true);
                }
                return;
            }
            int jours = (Integer) nouveau.getUserData();
            if (jours != periodeJours) {
                periodeJours = jours;
                chargerStatistiquesVentes();
            }
        });
    }

    private void configurerNavigationCartes() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();

        String vueVentes = AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE) ? "vente"
                : AccessControl.possede(utilisateur, Permission.CONSULTER_STATISTIQUES) ? "statistiques" : null;
        configurerCarte(carteVentes, vueVentes, "Ouvrir les ventes");

        String vueCa = AccessControl.possede(utilisateur, Permission.CONSULTER_STATISTIQUES) ? "statistiques"
                : AccessControl.possede(utilisateur, Permission.CONSULTER_FACTURE) ? "factures" : null;
        configurerCarte(carteChiffreAffaires, vueCa, "Ouvrir le détail du chiffre d'affaires");

        String vueMedicaments = AccessControl.possede(utilisateur, Permission.GERER_CATALOGUE) ? "medicaments" : null;
        configurerCarte(carteMedicaments, vueMedicaments, "Ouvrir le catalogue des médicaments");

        String vueClients = AccessControl.possede(utilisateur, Permission.GERER_CLIENTS) ? "clients" : null;
        configurerCarte(carteClients, vueClients, "Ouvrir la liste des clients");
    }

    private void configurerCarte(HBox carte, String vue, String description) {
        if (vue == null) {
            return;
        }
        carte.getStyleClass().add("kpi-card-clickable");
        carte.setCursor(Cursor.HAND);
        carte.setAccessibleText(description);
        Tooltip.install(carte, new Tooltip(description));
        carte.setOnMouseClicked(e -> naviguerVers(vue));
    }

    private void naviguerVers(String vue) {
        MainLayoutController layout = MainLayoutController.getInstance();
        if (layout != null) {
            layout.naviguerVers(vue);
        }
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
                badgeAlertes.setText("✓");
                labelAlertes.setText("Aucune alerte pour le moment.");
            } else {
                appliquerGraviteBandeau(resume.gravite());
                badgeAlertes.setText("!");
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
        badgeAlertes.setText("!");
        labelAlertes.setText(message);
    }

    private void chargerStatistiquesVentes() {
        chargerIndicateursVentes();
        chargerEvolutionVentes();
        chargerTopVendus();
        chargerVentesParCategorie();
    }

    private void chargerIndicateursVentes() {
        try {
            int ventesPeriode = statistiqueService.nombreVentes(periodeJours);
            double caPeriode = statistiqueService.chiffreAffaires(periodeJours);
            int ventesJour = statistiqueService.nombreVentesDuJour();
            double caJour = statistiqueService.chiffreAffairesDuJour();

            captionVentes.setText("Ventes (" + libellePeriodeCourt() + ")");
            captionChiffreAffaires.setText("Chiffre d'affaires (" + libellePeriodeCourt() + ")");
            labelVentesJour.setText(String.valueOf(ventesPeriode));
            labelChiffreAffaires.setText(formaterMontant(caPeriode));
            sousTitreVentes.setText(ventesJour + " aujourd'hui");
            sousTitreChiffreAffaires.setText(formaterMontant(caJour) + " aujourd'hui");
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement des indicateurs de ventes", e);
            labelVentesJour.setText("—");
            labelChiffreAffaires.setText("—");
            sousTitreVentes.setText("");
            sousTitreChiffreAffaires.setText("");
        }

        try {
            // « Clients actifs » : ceux qui ont effectivement acheté.
            labelNombreClients.setText(String.valueOf(statistiqueService.nombreClientsActifs()));
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement des clients actifs", e);
            labelNombreClients.setText("—");
        }
    }

    private void chargerEvolutionVentes() {
        try {
            List<VenteJournaliere> serie = statistiqueService.evolutionVentes(periodeJours);
            XYChart.Series<String, Number> ventes = new XYChart.Series<>();
            ventes.setName("Ventes");
            for (VenteJournaliere jour : serie) {
                String libelle = jour.getJour().format(
                        periodeJours <= 7 ? LIBELLE_JOUR : LIBELLE_JOUR_COURT);
                XYChart.Data<String, Number> donnee = new XYChart.Data<>(libelle, jour.getNombreVentes());
                personnaliserBarre(donnee,
                        jour.getJour().format(DATE_COMPLETE) + " : " + jour.getNombreVentes() + " vente(s)",
                        null);
                ventes.getData().add(donnee);
            }
            titreEvolution.setText("Évolution des ventes (" + libellePeriodeLong() + ")");
            chartVentes.getXAxis().setTickLabelRotation(periodeJours > 7 ? -45 : 0);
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
            List<ProduitVendu> produits = statistiqueService.topProduitsVendus(5, periodeJours);
            XYChart.Series<String, Number> top = new XYChart.Series<>();
            top.setName("Quantité vendue");
            for (ProduitVendu produit : produits) {
                XYChart.Data<String, Number> donnee =
                        new XYChart.Data<>(produit.getNom(), produit.getQuantite());
                personnaliserBarre(donnee,
                        produit.getNom() + " : " + produit.getQuantite()
                                + " unité(s) — CA " + formaterMontant(produit.getMontant()),
                        AccessControl.possede(SessionManager.getUtilisateurConnecte(), Permission.GERER_CATALOGUE)
                                ? () -> ouvrirMedicament(produit.getNom()) : null);
                top.getData().add(donnee);
            }
            titreTopVendus.setText("Produits les plus vendus (5) — " + libellePeriodeCourt());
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
            List<CategorieVente> categories = statistiqueService.ventesParCategorie(periodeJours);
            XYChart.Series<String, Number> parCategorie = new XYChart.Series<>();
            parCategorie.setName("CA");
            for (CategorieVente categorie : categories) {
                XYChart.Data<String, Number> donnee =
                        new XYChart.Data<>(categorie.getNom(), categorie.getMontant());
                personnaliserBarre(donnee,
                        categorie.getNom() + " : CA " + formaterMontant(categorie.getMontant())
                                + " — " + categorie.getQuantite() + " unité(s)",
                        AccessControl.possede(SessionManager.getUtilisateurConnecte(), Permission.GERER_CATALOGUE)
                                ? () -> ouvrirCategorie(categorie.getNom()) : null);
                parCategorie.getData().add(donnee);
            }
            titreCategories.setText("Chiffre d'affaires par catégorie — " + libellePeriodeCourt());
            initialiserBarres(chartVentesCategorie, parCategorie);
            afficherEtatVide(etatVideCategories, categories.isEmpty());
        } catch (Exception e) {
            Log.erreur("Erreur lors du chargement du chiffre d'affaires par catégorie", e);
            chartVentesCategorie.getData().clear();
            afficherEtatVide(etatVideCategories, true);
        }
    }

    private void ouvrirMedicament(String nom) {
        MedicamentController.demanderRecherche(nom);
        naviguerVers("medicaments");
    }

    private void ouvrirCategorie(String nom) {
        MedicamentController.demanderFiltreCategorie(nom);
        naviguerVers("medicaments");
    }

    private String libellePeriodeCourt() {
        return periodeJours + " j";
    }

    private String libellePeriodeLong() {
        return periodeJours + " jours";
    }

    private void personnaliserBarre(XYChart.Data<String, Number> donnee, String infobulle, Runnable action) {
        Tooltip bulle = new Tooltip(infobulle);
        if (donnee.getNode() != null) {
            appliquerInfobulle(donnee.getNode(), bulle, action);
        } else {
            donnee.nodeProperty().addListener((obs, ancien, node) ->
                    appliquerInfobulle(node, bulle, action));
        }
    }

    private void appliquerInfobulle(Node node, Tooltip bulle, Runnable action) {
        if (node == null) {
            return;
        }
        Tooltip.install(node, bulle);
        if (action != null) {
            node.setCursor(Cursor.HAND);
            node.setOnMouseClicked(e -> action.run());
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

package application.controller;

import application.model.Utilisateur;
import application.util.SessionManager;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainLayoutController implements Initializable {

    private static final String BASE = "/ressources/com/pharmacy/fxml/";

    @FXML private StackPane contentArea;
    @FXML private Label labelUtilisateurConnecte;
    @FXML private Label labelStatut;

    @FXML private Hyperlink linkDashboard;
    @FXML private Hyperlink linkMedicaments;
    @FXML private Hyperlink linkCategories;
    @FXML private Hyperlink linkFournisseurs;
    @FXML private Hyperlink linkStock;
    @FXML private Hyperlink linkClients;
    @FXML private Hyperlink linkVente;
    @FXML private Hyperlink linkFactures;
    @FXML private Hyperlink linkStatistiques;
    @FXML private Hyperlink linkUtilisateurs;

    private static MainLayoutController instance;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
//        instance = this;
//
//        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
//        labelUtilisateurConnecte.setText(utilisateur.getPrenom() + " " + utilisateur.getNom());
//
//        // Contrôle d'accès par rôle (cahier des charges Interface 11 : "réservée au
//        // DISI / administrateur"). Note : contrairement à ta proposition initiale,
//        // "Statistiques" n'est PAS réservé à l'admin — la section 4.1.1 précise que
//        // le pharmacien peut aussi "consulter... les rapports et les statistiques".
//        boolean estAdministrateur = "Administrateur".equals(utilisateur.getRole());
//        linkUtilisateurs.setVisible(estAdministrateur);
//        linkUtilisateurs.setManaged(estAdministrateur); // évite l'espace vide dans la sidebar si masqué
//
//        chargerVue(BASE + "dashboard.fxml", linkDashboard);
    }

    public static MainLayoutController getInstance() {
        return instance;
    }

    // Point d'entrée générique : n'importe quelle vue déjà affichée dans contentArea
    // peut appeler LayoutController.getInstance().naviguerVers(...) pour changer d'écran
    // sans connaître la structure interne de la coque.
    public void naviguerVers(String nomVue) {
        switch (nomVue) {
            case "dashboard" -> loadDashboard();
            case "medicaments" -> loadMedicaments();
            case "categories" -> loadCategories();
            case "fournisseurs" -> loadFournisseurs();
            case "stock" -> loadStock();
            case "clients" -> loadClients();
            case "vente" -> loadVente();
            case "factures" -> loadFactures();
            case "statistiques" -> loadStatistiques();
            case "utilisateurs" -> loadUtilisateurs();
            default -> throw new IllegalArgumentException("Vue inconnue : " + nomVue);
        }
    }

    @FXML private void loadDashboard()     { chargerVue(BASE + "dashboard.fxml", linkDashboard); }
    @FXML private void loadMedicaments()   { chargerVue(BASE + "medicament.fxml", linkMedicaments); }
    @FXML private void loadCategories()    { chargerVue(BASE + "categorie.fxml", linkCategories); }
    @FXML private void loadFournisseurs()  { chargerVue(BASE + "fournisseur.fxml", linkFournisseurs); }
    @FXML private void loadStock()         { chargerVue(BASE + "stock.fxml", linkStock); }
    @FXML private void loadClients()       { chargerVue(BASE + "client.fxml", linkClients); }
    @FXML private void loadVente()         { chargerVue(BASE + "vente.fxml", linkVente); }
    @FXML private void loadFactures()      { chargerVue(BASE + "facture.fxml", linkFactures); }
    @FXML private void loadStatistiques()  { chargerVue(BASE + "statistique.fxml", linkStatistiques); }

    @FXML
    private void loadUtilisateurs() {
        // Double vérification côté code, pas seulement via setVisible() dans initialize() :
        // un lien masqué côté UI n'empêche pas un appel programmatique détourné.
//        if (!"Administrateur".equals(SessionManager.getUtilisateurConnecte().getRole())) {
//            new Alert(Alert.AlertType.ERROR, "Accès réservé au DISI / administrateur.").showAndWait();
//            return;
//        }
//        chargerVue(BASE + "utilisateur.fxml", linkUtilisateurs);
    }

    @FXML
    private void seDeconnecter() {
//        SessionManager.deconnecter();
//        try {
//            Parent root = FXMLLoader.load(getClass().getResource(BASE + "login.fxml"));
//            Stage stage = (Stage) contentArea.getScene().getWindow();
//            stage.setScene(new Scene(root, 1280, 900));
//            stage.setTitle("Connexion");
//        } catch (Exception e) {
//            new Alert(Alert.AlertType.ERROR, "Erreur lors de la déconnexion : " + e.getMessage()).showAndWait();
//        }
    }

    // Coeur du "templating" : on ne touche jamais rootPane/BorderPane, seulement
    // le contenu de contentArea. C'est ça qui évite le rechargement de fenêtre.
    private void chargerVue(String cheminFxml, Hyperlink lienActif) {
        try {
            Parent vue = FXMLLoader.load(getClass().getResource(cheminFxml));
            contentArea.getChildren().setAll(vue);
            marquerLienActif(lienActif);
            labelStatut.setText("Prêt.");
        } catch (Exception e) {
            labelStatut.setText("Erreur de chargement de la vue.");
            new Alert(Alert.AlertType.ERROR, "Impossible de charger " + cheminFxml + " : " + e.getMessage()).showAndWait();
        }
    }

    private void marquerLienActif(Hyperlink lienActif) {
        List<Hyperlink> tousLesLiens = List.of(
                linkDashboard, linkMedicaments, linkCategories, linkFournisseurs,
                linkStock, linkClients, linkVente, linkFactures, linkStatistiques, linkUtilisateurs);

        for (Hyperlink lien : tousLesLiens) {
            lien.getStyleClass().remove("nav-item-active");
            if (!lien.getStyleClass().contains("nav-item")) {
                lien.getStyleClass().add("nav-item");
            }
        }
        lienActif.getStyleClass().remove("nav-item");
        lienActif.getStyleClass().add("nav-item-active");
    }
}
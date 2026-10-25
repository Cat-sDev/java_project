package application.controller;

import application.model.Utilisateur;
import application.service.JournalActiviteService;
import application.service.SuiviDemandes;
import application.util.AccessControl;
import application.util.AlertUtil;
import application.util.Log;
import application.util.PanierClient;
import application.util.Permission;
import application.util.SceneUtil;
import application.util.SessionManager;

import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;

public class MainLayoutController implements Initializable {

    private static final String BASE = SceneUtil.BASE_FXML;

    // Seuls écrans qu'un client peut charger dans la coque.
    private static final Set<String> VUES_CLIENT = Set.of(
            BASE + "reservation_client.fxml",
            BASE + "achat.fxml",
            BASE + "profil_client.fxml");

    private ChangeListener<Number> ecouteurCompteurVente;

    @FXML private StackPane contentArea;
    @FXML private Label labelUtilisateurConnecte;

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

    // Liens de l'espace client
    @FXML private Hyperlink linkMesReservations;
    @FXML private Hyperlink linkMesAchats;
    @FXML private Hyperlink linkProfilClient;
    @FXML private Hyperlink linkCatalogue;

    private static MainLayoutController instance;
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        instance = this;

        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        labelUtilisateurConnecte.setText(utilisateur.getPrenom() + " " + utilisateur.getNom());

        appliquerVisibiliteParRole(utilisateur);

        if (!estClient() && AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE)) {
            ecouteurCompteurVente = (obs, ancien, nouveau) -> mettreAJourCompteurVente(nouveau.intValue());
            SuiviDemandes.clientsEnAttenteProperty().addListener(ecouteurCompteurVente);
            SuiviDemandes.demarrer();
        }

        String role = utilisateur.getRole();
        if ("Administrateur".equals(role)) {
            chargerVue(BASE + "dashboard.fxml", linkDashboard);
        } else if ("Pharmacien".equals(role)) {
            chargerVue(BASE + "vente.fxml", linkVente);
        } else if ("Client".equals(role)) {
            chargerVue(BASE + "reservation_client.fxml", linkMesReservations);
        }
    }

    private boolean estClient() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        return utilisateur != null && "Client".equals(utilisateur.getRole());
    }

    private void appliquerVisibiliteParRole(Utilisateur utilisateur) {
        boolean client = "Client".equals(utilisateur.getRole());

        // Liens professionnels : jamais visibles pour un client, quoi que dise AccessControl.
        afficherSi(linkMedicaments, !client && AccessControl.possede(utilisateur, Permission.GERER_CATALOGUE));
        afficherSi(linkCategories, !client && AccessControl.possede(utilisateur, Permission.GERER_CATALOGUE));
        afficherSi(linkFournisseurs, !client && AccessControl.possede(utilisateur, Permission.GERER_FOURNISSEUR));
        afficherSi(linkStock, !client && AccessControl.possede(utilisateur, Permission.GERER_STOCK));
        afficherSi(linkClients, !client && AccessControl.possede(utilisateur, Permission.GERER_CLIENTS));
        afficherSi(linkVente, !client && AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE));
        afficherSi(linkFactures, !client && AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE));
        afficherSi(linkStatistiques, !client && AccessControl.possede(utilisateur, Permission.CONSULTER_STATISTIQUES));
        afficherSi(linkUtilisateurs, !client && AccessControl.possede(utilisateur, Permission.GERER_UTILISATEURS));
        afficherSi(linkDashboard, !client && AccessControl.possede(utilisateur, Permission.CONSULTER_DASHBOARD));
        afficherSi(linkMesReservations, client && AccessControl.possede(utilisateur, Permission.CONSULTER_HISTORIQUE));
        afficherSi(linkMesAchats, client && AccessControl.possede(utilisateur, Permission.CONSULTER_HISTORIQUE));
        afficherSi(linkProfilClient, client);
        afficherSi(linkCatalogue, client);

    }

    private void afficherSi(Hyperlink lien, boolean visible) {
        lien.setVisible(visible);
        lien.setManaged(visible);
    }

    public static MainLayoutController getInstance() {
        return instance;
    }

    public void actualiserUtilisateurConnecte() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        if (utilisateur != null) {
            labelUtilisateurConnecte.setText(utilisateur.getPrenom() + " " + utilisateur.getNom());
        }
    }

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
            case "reservation_client" -> loadMesReservations();
            case "achat" -> loadMesAchats();
            case "profil_client" -> loadProfilClient();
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

    @FXML private void loadMesReservations() { chargerVueClient(BASE + "reservation_client.fxml", linkMesReservations); }
    @FXML private void loadMesAchats()       { chargerVueClient(BASE + "achat.fxml", linkMesAchats); }
    @FXML private void loadProfilClient()    { chargerVueClient(BASE + "profil_client.fxml", linkProfilClient); }

    @FXML
    private void loadUtilisateurs() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_UTILISATEURS);
        chargerVue(BASE + "utilisateur.fxml", linkUtilisateurs);
    }

    // Retour au catalogue public (le client reste connecté).
    @FXML
    private void retourCatalogue() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(contentArea), BASE + "public_home.fxml", "Espace public");
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir le catalogue : " + e.getMessage());
        }
    }

    @FXML
    private void seDeconnecter() {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        boolean client = estClient();
        Log.info("Déconnexion : " + (connecte != null ? connecte.getPrenom() + " " + connecte.getNom() : "?"));
        journalActiviteService.enregistrer("Déconnexion");

        if (ecouteurCompteurVente != null) {
            SuiviDemandes.clientsEnAttenteProperty().removeListener(ecouteurCompteurVente);
            SuiviDemandes.arreter();
        }

        PanierClient.vider();
        SessionManager.deconnecter();
        try {
            SceneUtil.afficher(SceneUtil.stageDe(contentArea),
                    BASE + (client ? "public_home.fxml" : "login.fxml"),
                    client ? "Espace public" : "Connexion");
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de la déconnexion : " + e.getMessage());
        }
    }

    private void mettreAJourCompteurVente(int nombre) {
        linkVente.setText(nombre > 0 ? "Vente (" + nombre + ")" : "Vente");
    }

    private void chargerVueClient(String cheminFxml, Hyperlink lienActif) {
        if (!estClient()) {
            AlertUtil.erreur("Cet écran est réservé aux clients connectés.");
            return;
        }
        chargerVue(cheminFxml, lienActif);
    }

    private void chargerVue(String cheminFxml, Hyperlink lienActif) {
        // Défense en profondeur : un client ne charge que ses propres écrans.
        if (estClient() && !VUES_CLIENT.contains(cheminFxml)) {
            AlertUtil.erreur("Cet écran est réservé au personnel de la pharmacie.");
            return;
        }
        try {
            Parent vue = SceneUtil.charger(cheminFxml);
            contentArea.getChildren().setAll(vue);
            marquerLienActif(lienActif);
        } catch (Exception e) {
            AlertUtil.erreur("Impossible de charger " + cheminFxml + " : " + e.getMessage());
        }
    }

    private void marquerLienActif(Hyperlink lienActif) {
        List<Hyperlink> tousLesLiens = List.of(
                linkDashboard, linkMedicaments, linkCategories, linkFournisseurs,
                linkStock, linkClients, linkVente, linkFactures, linkStatistiques, linkUtilisateurs,
                linkMesReservations, linkMesAchats, linkProfilClient, linkCatalogue);

        for (Hyperlink lien : tousLesLiens) {
            lien.getStyleClass().remove("hl-item-active");
            if (!lien.getStyleClass().contains("hl-item")) {
                lien.getStyleClass().add("hl-item");
            }
        }
        lienActif.getStyleClass().remove("hl-item");
        lienActif.getStyleClass().add("hl-item-active");
    }
}
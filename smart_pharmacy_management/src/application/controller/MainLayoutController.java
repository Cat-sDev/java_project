package application.controller;

import application.model.Utilisateur;
import application.service.JournalActiviteService;
import application.service.SuiviDemandes;
import application.service.SuiviOrdonnances;
import application.util.AccessControl;
import application.util.AlertUtil;
import application.util.Log;
import application.util.PanierClient;
import application.util.ParametresAffichage;
import application.util.Permission;
import application.util.SceneUtil;
import application.util.SessionManager;
import application.util.VeilleSession;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;

public class MainLayoutController implements Initializable {

    private static final String BASE = SceneUtil.BASE_FXML;

    // Seuls écrans qu'un client peut charger dans la coque.
    private static final Set<String> VUES_CLIENT = Set.of(
            BASE + "reservation_client.fxml",
            BASE + "achat.fxml",
            BASE + "profil_client.fxml",
            BASE + "catalogue_client.fxml");

    private static final Map<String, String> TITRES_VUES = Map.ofEntries(
            Map.entry(BASE + "dashboard.fxml", "Tableau de bord"),
            Map.entry(BASE + "medicament.fxml", "Médicaments"),
            Map.entry(BASE + "fournisseur.fxml", "Fournisseurs"),
            Map.entry(BASE + "stock.fxml", "Stock"),
            Map.entry(BASE + "client.fxml", "Clients"),
            Map.entry(BASE + "vente.fxml", "Vente"),
            Map.entry(BASE + "ordonnance_pharmacien.fxml", "Ordonnances"),
            Map.entry(BASE + "facture.fxml", "Factures"),
            Map.entry(BASE + "ventes_commandes.fxml", "Ventes & commandes"),
            Map.entry(BASE + "statistique.fxml", "Statistiques"),
            Map.entry(BASE + "utilisateur.fxml", "Utilisateurs"),
            Map.entry(BASE + "journal_activite.fxml", "Journal d'activité"),
            Map.entry(BASE + "reservation_client.fxml", "Mes réservations"),
            Map.entry(BASE + "achat.fxml", "Mes achats"),
            Map.entry(BASE + "profil_client.fxml", "Mon profil"),
            Map.entry(BASE + "catalogue_client.fxml", "Catalogue"));

    private ChangeListener<Number> ecouteurCompteurVente;
    private ChangeListener<Number> ecouteurCompteurOrdonnances;
    private String vueCourante;
    private Hyperlink lienCourant;

    @FXML private StackPane contentArea;
    @FXML private Label labelUtilisateurConnecte;
    @FXML private Label labelRoleUtilisateur;
    @FXML private Label labelInitialesUtilisateur;
    @FXML private Label labelTopbarTitle;
    @FXML private Label labelTopbarSub;
    @FXML private Label labelAvatarTopbar;
    @FXML private Label labelGroupePilotage;
    @FXML private Label labelGroupeGestion;
    @FXML private Label labelGroupeRelation;
    @FXML private Label labelGroupeAdmin;
    @FXML private Label labelGroupeClient;
    @FXML private ComboBox<ParametresAffichage.TailleTexte> selecteurTailleTexte;

    @FXML private Hyperlink linkDashboard;
    @FXML private Hyperlink linkMedicaments;
    @FXML private Hyperlink linkFournisseurs;
    @FXML private Hyperlink linkStock;
    @FXML private Hyperlink linkClients;
    @FXML private Hyperlink linkVente;
    @FXML private Hyperlink linkOrdonnances;
    @FXML private Hyperlink linkFactures;
    @FXML private Hyperlink linkVentesCommandes;
    @FXML private Hyperlink linkStatistiques;
    @FXML private Hyperlink linkUtilisateurs;
    @FXML private Hyperlink linkJournal;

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
        ParametresAffichage.configurerSelecteur(selecteurTailleTexte);

        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        mettreAJourUtilisateur(utilisateur);

        appliquerVisibiliteParRole(utilisateur);

        // Veille de session : administrateurs et pharmaciens seulement.
        // Le client reste sur l'espace public. On attend la fin du chargement
        // (runLater) : la vue n'a pas encore de scène pendant initialize().
        if (!estClient()) {
            Platform.runLater(() -> {
                if (SessionManager.estConnecte() && !estClient()) {
                    VeilleSession.demarrer(SceneUtil.stageDe(contentArea), () -> {
                        // Si l'utilisateur s'est déconnecté entre-temps, il n'y a
                        // plus de session à fermer.
                        if (SessionManager.estConnecte()) {
                            deconnecter(true);
                        }
                    });
                }
            });
        }

        if (!estClient() && AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE)) {
            ecouteurCompteurVente = (obs, ancien, nouveau) -> mettreAJourCompteurVente(nouveau.intValue());
            SuiviDemandes.clientsEnAttenteProperty().addListener(ecouteurCompteurVente);
            SuiviDemandes.demarrer();
        }

        if (!estClient() && AccessControl.possede(utilisateur, Permission.GERER_ORDONNANCE)) {
            ecouteurCompteurOrdonnances = (obs, ancien, nouveau) ->
                    mettreAJourCompteurOrdonnances(nouveau.intValue());
            SuiviOrdonnances.enAttenteProperty().addListener(ecouteurCompteurOrdonnances);
            SuiviOrdonnances.demarrer();
        }

        String role = utilisateur.getRole();
        if ("Administrateur".equals(role)) {
            chargerVue(BASE + "dashboard.fxml", linkDashboard);
        } else if ("Pharmacien".equals(role)) {
            chargerVue(BASE + "vente.fxml", linkVente);
        } else if ("Client".equals(role)) {
            chargerVue(BASE + "reservation_client.fxml", linkMesReservations);
        }

        Platform.runLater(() -> {
            if (lienCourant != null && lienCourant.isVisible()) {
                lienCourant.requestFocus();
            }
        });
    }

    private boolean estClient() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        return utilisateur != null && "Client".equals(utilisateur.getRole());
    }

    private void appliquerVisibiliteParRole(Utilisateur utilisateur) {
        boolean client = "Client".equals(utilisateur.getRole());

        // Liens professionnels : jamais visibles pour un client, quoi que dise AccessControl.
        afficherSi(linkMedicaments, !client && AccessControl.possede(utilisateur, Permission.GERER_CATALOGUE));
        afficherSi(linkFournisseurs, !client && AccessControl.possede(utilisateur, Permission.GERER_FOURNISSEUR));
        afficherSi(linkStock, !client && AccessControl.possede(utilisateur, Permission.GERER_STOCK));
        afficherSi(linkClients, !client && AccessControl.possede(utilisateur, Permission.GERER_CLIENTS));
        afficherSi(linkVente, !client && AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE));
        afficherSi(linkOrdonnances, !client && AccessControl.possede(utilisateur, Permission.GERER_ORDONNANCE));
        afficherSi(linkFactures, !client && AccessControl.possede(utilisateur, Permission.CONSULTER_FACTURE));
        afficherSi(linkVentesCommandes, !client && AccessControl.possede(utilisateur, Permission.CONSULTER_FACTURE));
        afficherSi(linkStatistiques, !client && AccessControl.possede(utilisateur, Permission.CONSULTER_STATISTIQUES));
        afficherSi(linkUtilisateurs, !client && AccessControl.possede(utilisateur, Permission.GERER_UTILISATEURS));
        afficherSi(linkJournal, !client && AccessControl.possede(utilisateur, Permission.SUPERVISER_SYSTEME));
        afficherSi(linkDashboard, !client && AccessControl.possede(utilisateur, Permission.CONSULTER_DASHBOARD));
        afficherSi(linkMesReservations, client && AccessControl.possede(utilisateur, Permission.CONSULTER_HISTORIQUE));
        afficherSi(linkMesAchats, client && AccessControl.possede(utilisateur, Permission.CONSULTER_HISTORIQUE));
        afficherSi(linkProfilClient, client && AccessControl.possede(utilisateur, Permission.GERER_PROFIL));
        afficherSi(linkCatalogue, client && AccessControl.possede(utilisateur, Permission.CONSULTER_MEDICAMENT));

        afficherGroupe(labelGroupePilotage, linkDashboard.isVisible() || linkStatistiques.isVisible());
        afficherGroupe(labelGroupeGestion,
                linkMedicaments.isVisible() || linkFournisseurs.isVisible() || linkStock.isVisible());
        afficherGroupe(labelGroupeRelation,
                linkClients.isVisible() || linkVente.isVisible()
                        || linkOrdonnances.isVisible() || linkFactures.isVisible()
                        || linkVentesCommandes.isVisible());
        afficherGroupe(labelGroupeAdmin, linkUtilisateurs.isVisible() || linkJournal.isVisible());
        afficherGroupe(labelGroupeClient,
                linkCatalogue.isVisible() || linkMesReservations.isVisible()
                        || linkMesAchats.isVisible() || linkProfilClient.isVisible());
    }

    private void afficherGroupe(Label groupe, boolean visible) {
        groupe.setVisible(visible);
        groupe.setManaged(visible);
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
            mettreAJourUtilisateur(utilisateur);
        }
    }

    private void mettreAJourUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null) {
            return;
        }

        labelUtilisateurConnecte.setText(utilisateur.getPrenom() + " " + utilisateur.getNom());
        labelRoleUtilisateur.setText(utilisateur.getRole());

        String initiales = initiales(utilisateur);
        labelInitialesUtilisateur.setText(initiales);
        labelAvatarTopbar.setText(initiales);

        if (vueCourante != null) {
            mettreAJourEntete(vueCourante);
        }
    }

    private String initiales(Utilisateur utilisateur) {
        StringBuilder initiales = new StringBuilder();
        if (utilisateur.getPrenom() != null && !utilisateur.getPrenom().isBlank()) {
            initiales.append(utilisateur.getPrenom().substring(0, 1));
        }
        if (utilisateur.getNom() != null && !utilisateur.getNom().isBlank()) {
            initiales.append(utilisateur.getNom().substring(0, 1));
        }
        return initiales.isEmpty() ? "?" : initiales.toString().toUpperCase();
    }

    private void mettreAJourEntete(String cheminFxml) {
        labelTopbarTitle.setText(TITRES_VUES.getOrDefault(cheminFxml, "Espace Tawfekh Pharmacie"));

        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        String role = utilisateur != null ? utilisateur.getRole() : "";
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH));
        String dateCapitalisee = Character.toUpperCase(date.charAt(0)) + date.substring(1);
        labelTopbarSub.setText(role.isBlank() ? dateCapitalisee : dateCapitalisee + "  ·  " + role);
    }

    @FXML
    private void actualiserVue() {
        if (vueCourante != null) {
            chargerVue(vueCourante, lienCourant);
        }
    }

    public void naviguerVers(String nomVue) {
        switch (nomVue) {
            case "dashboard" -> loadDashboard();
            case "medicaments", "categories" -> loadMedicaments();
            case "fournisseurs" -> loadFournisseurs();
            case "stock" -> loadStock();
            case "clients" -> loadClients();
            case "vente" -> loadVente();
            case "ordonnances" -> loadOrdonnances();
            case "factures" -> loadFactures();
            case "ventes-commandes" -> loadVentesCommandes();
            case "statistiques" -> loadStatistiques();
            case "utilisateurs" -> loadUtilisateurs();
            case "journal" -> loadJournal();
            case "reservation_client" -> loadMesReservations();
            case "achat" -> loadMesAchats();
            case "profil_client" -> loadProfilClient();
            case "catalogue_client" -> loadCatalogueClient();
            default -> throw new IllegalArgumentException("Vue inconnue : " + nomVue);
        }
    }

    @FXML private void loadDashboard()     { chargerVue(BASE + "dashboard.fxml", linkDashboard); }
    @FXML private void loadMedicaments()   { chargerVue(BASE + "medicament.fxml", linkMedicaments); }
    @FXML private void loadFournisseurs()  { chargerVue(BASE + "fournisseur.fxml", linkFournisseurs); }
    @FXML private void loadStock()         { chargerVue(BASE + "stock.fxml", linkStock); }
    @FXML private void loadClients()       { chargerVue(BASE + "client.fxml", linkClients); }
    @FXML private void loadVente()         { chargerVue(BASE + "vente.fxml", linkVente); }
    @FXML
    private void loadFactures() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_FACTURE);
        chargerVue(BASE + "facture.fxml", linkFactures);
    }

    @FXML
    private void loadVentesCommandes() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_FACTURE);
        chargerVue(BASE + "ventes_commandes.fxml", linkVentesCommandes);
    }

    @FXML
    private void loadOrdonnances() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_ORDONNANCE);
        chargerVue(BASE + "ordonnance_pharmacien.fxml", linkOrdonnances);
    }
    @FXML private void loadStatistiques()  { chargerVue(BASE + "statistique.fxml", linkStatistiques); }

    @FXML
    private void loadMesReservations() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_HISTORIQUE);
        chargerVueClient(BASE + "reservation_client.fxml", linkMesReservations);
    }

    @FXML
    private void loadMesAchats() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_HISTORIQUE);
        chargerVueClient(BASE + "achat.fxml", linkMesAchats);
    }

    @FXML
    private void loadProfilClient() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_PROFIL);
        chargerVueClient(BASE + "profil_client.fxml", linkProfilClient);
    }

    @FXML
    private void loadCatalogueClient() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_MEDICAMENT);
        chargerVueClient(BASE + "catalogue_client.fxml", linkCatalogue);
    }

    @FXML
    private void loadUtilisateurs() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_UTILISATEURS);
        chargerVue(BASE + "utilisateur.fxml", linkUtilisateurs);
    }

    @FXML
    private void loadJournal() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.SUPERVISER_SYSTEME);
        chargerVue(BASE + "journal_activite.fxml", linkJournal);
    }

    @FXML
    private void seDeconnecter() {
        deconnecter(false);
    }

    /**
     * Ferme la session et revient à l'écran de connexion.
     *
     * @param pourInactivite true quand la veille de session a atteint sa limite :
     *                       l'action est alors tracée séparément dans le journal.
     */
    public void deconnecter(boolean pourInactivite) {
        VeilleSession.arreter();

        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        boolean client = estClient();
        String nom = connecte != null ? connecte.getPrenom() + " " + connecte.getNom() : "?";
        String action = pourInactivite
                ? "Déconnexion automatique (inactivité)"
                : "Déconnexion";
        Log.info(action + " : " + nom);
        journalActiviteService.enregistrer(action);

        if (ecouteurCompteurVente != null) {
            SuiviDemandes.clientsEnAttenteProperty().removeListener(ecouteurCompteurVente);
            SuiviDemandes.arreter();
        }
        if (ecouteurCompteurOrdonnances != null) {
            SuiviOrdonnances.enAttenteProperty().removeListener(ecouteurCompteurOrdonnances);
            SuiviOrdonnances.arreter();
        }

        PanierClient.vider();
        SessionManager.deconnecter();

        // En automatique, on ferme aussi les fenêtres restées ouvertes (panier,
        // formulaire...) pour ne pas les laisser au-dessus de l'écran de connexion.
        if (pourInactivite) {
            fermerFenetresSecondaires();
        }

        try {
            SceneUtil.afficher(SceneUtil.stageDe(contentArea),
                    BASE + (client ? "public_home.fxml" : "login.fxml"),
                    client ? "Tawfekh Pharmacie - Espace public" : "Tawfekh Pharmacie - Connexion");
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de la déconnexion : " + e.getMessage());
            return;
        }

        if (pourInactivite) {
            AlertUtil.info("Votre session a été fermée automatiquement après "
                    + VeilleSession.dureeTexte() + " sans activité.");
        }
    }

    private void fermerFenetresSecondaires() {
        if (contentArea.getScene() == null) {
            return;
        }
        Window principale = contentArea.getScene().getWindow();
        for (Window fenetre : List.copyOf(Window.getWindows())) {
            if (fenetre != principale && fenetre.isShowing()) {
                fenetre.hide();
            }
        }
    }

    private void mettreAJourCompteurVente(int nombre) {
        linkVente.setText(nombre > 0 ? "Vente (" + nombre + ")" : "Vente");
    }

    private void mettreAJourCompteurOrdonnances(int nombre) {
        linkOrdonnances.setText(nombre > 0 ? "Ordonnances (" + nombre + ")" : "Ordonnances");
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
            vueCourante = cheminFxml;
            lienCourant = lienActif;
            mettreAJourEntete(cheminFxml);
        } catch (Exception e) {
            AlertUtil.erreur("Impossible de charger " + cheminFxml + " : " + e.getMessage());
        }
    }

    private void marquerLienActif(Hyperlink lienActif) {
        List<Hyperlink> tousLesLiens = List.of(
                linkDashboard, linkMedicaments, linkFournisseurs,
                linkStock, linkClients, linkVente, linkOrdonnances, linkFactures,
                linkVentesCommandes, linkStatistiques, linkUtilisateurs, linkJournal,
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

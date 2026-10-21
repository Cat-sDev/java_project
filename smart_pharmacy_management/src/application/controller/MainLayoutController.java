package application.controller;

import application.exception.DAOException;
import application.model.Utilisateur;
import application.service.JournalActiviteService;
import application.service.SuiviDemandes;
import application.util.AccessControl;
import application.util.Permission;
import application.util.AlertUtil;
import application.util.Log;
import application.util.SceneUtil;
import application.util.SessionManager;

import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainLayoutController implements Initializable {

    private static final String BASE = SceneUtil.BASE_FXML;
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

    private static MainLayoutController instance;
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        instance = this;

        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        labelUtilisateurConnecte.setText(utilisateur.getPrenom() + " " + utilisateur.getNom());

        appliquerVisibiliteParRole(utilisateur);

        if (AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE)) {
            ecouteurCompteurVente = (obs, ancien, nouveau) -> mettreAJourCompteurVente(nouveau.intValue());
            SuiviDemandes.clientsEnAttenteProperty().addListener(ecouteurCompteurVente);
            SuiviDemandes.demarrer();
        }

        chargerVue(BASE + "dashboard.fxml", linkDashboard);
    }

    private void appliquerVisibiliteParRole(Utilisateur utilisateur) {
        afficherSi(linkMedicaments, AccessControl.possede(utilisateur, Permission.GERER_CATALOGUE));
        afficherSi(linkCategories, AccessControl.possede(utilisateur, Permission.GERER_CATALOGUE));
        afficherSi(linkFournisseurs, AccessControl.possede(utilisateur, Permission.GERER_FOURNISSEUR));
        afficherSi(linkStock, AccessControl.possede(utilisateur, Permission.GERER_STOCK));
        afficherSi(linkClients, AccessControl.possede(utilisateur, Permission.GERER_CLIENTS));
        afficherSi(linkVente, AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE));
        afficherSi(linkFactures, AccessControl.possede(utilisateur, Permission.ENREGISTRER_VENTE));
        afficherSi(linkStatistiques, AccessControl.possede(utilisateur, Permission.CONSULTER_STATISTIQUES));
        afficherSi(linkUtilisateurs, AccessControl.possede(utilisateur, Permission.GERER_UTILISATEURS));
        afficherSi(linkDashboard, AccessControl.possede(utilisateur, Permission.CONSULTER_DASHBOARD));
    }

    private void afficherSi(Hyperlink box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }

    public static MainLayoutController getInstance() {
        return instance;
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
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_UTILISATEURS);
        chargerVue(BASE + "utilisateur.fxml", linkUtilisateurs);
    }

    @FXML
    private void seDeconnecter() {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        Log.info("Déconnexion : " + (connecte != null ? connecte.getPrenom() + " " + connecte.getNom() : "?"));
        journalActiviteService.enregistrer("Déconnexion");

        if (ecouteurCompteurVente != null) {
            SuiviDemandes.clientsEnAttenteProperty().removeListener(ecouteurCompteurVente);
        }
        SuiviDemandes.arreter();


        SessionManager.deconnecter();
        try {
            SceneUtil.afficher(SceneUtil.stageDe(contentArea), BASE + "login.fxml", "Connexion");
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de la déconnexion : " + e.getMessage());
        }
    }

    private void mettreAJourCompteurVente(int nombre) {
        linkVente.setText(nombre > 0 ? "Vente (" + nombre + ")" : "Vente");
    }


    private void chargerVueProtegee(String cheminFxml, Hyperlink lienActif, Permission permission) {
        try {
            AccessControl.exiger(SessionManager.getUtilisateurConnecte(), permission);
            chargerVue(cheminFxml, lienActif);
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void chargerVue(String cheminFxml, Hyperlink lienActif) {
        try {
            Parent vue = SceneUtil.charger(cheminFxml);
            contentArea.getChildren().setAll(vue);
            marquerLienActif(lienActif);
//            labelStatut.setText("Prêt.");
        } catch (Exception e) {
            AlertUtil.erreur("Impossible de charger " + cheminFxml + " : " + e.getMessage());
        }
    }

    private void marquerLienActif(Hyperlink lienActif) {
        List<Hyperlink> tousLesLiens = List.of(
                linkDashboard, linkMedicaments, linkCategories, linkFournisseurs,
                linkStock, linkClients, linkVente, linkFactures, linkStatistiques, linkUtilisateurs);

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
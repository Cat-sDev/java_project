package application.controller;

import application.exception.DAOException;
import application.model.*;
import application.service.MedicamentService;
import application.service.JournalActiviteService;
import application.service.ReservationService;
import application.service.StockService;
import application.util.Log;
import application.util.SceneUtil;
import application.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PublicHomeController implements Initializable {

    @FXML private TextField txtRecherche;
    @FXML private FlowPane conteneurMedicaments;
    @FXML private HBox zoneNonConnecte;
    @FXML private HBox zoneConnecte;
    @FXML private Label labelBienvenue;
    @FXML private Button boutonPanier;

    private final ReservationService reservationService = new ReservationService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();
    private final ObservableList<Reservation> panier = FXCollections.observableArrayList();    private final MedicamentService medicamentService = new MedicamentService();
    private final StockService stockService = new StockService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        afficherMedicaments(medicamentService.trouverTous());
        mettreAJourEtatConnexion();
    }


    @FXML
    private void ouvrirConnexion() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(zoneNonConnecte),
                    SceneUtil.BASE_FXML + "login.fxml", "Connexion - Espace professionnel");
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur lors du chargement de la connexion : " + e.getMessage()).showAndWait();
        }
    }


    @FXML
    private void rechercherMedicament() {
        String motCle = txtRecherche.getText();
        afficherMedicaments(motCle == null || motCle.isBlank()
                ? medicamentService.trouverTous()
                : medicamentService.rechercherParNom(motCle));
    }


    private void afficherMedicaments(List<Medicament> medicaments) {
        conteneurMedicaments.getChildren().clear();

        Map<Integer, Stock> stocksParMedicament = stockService.trouverTous().stream()
                .filter(stock -> stock.getMedicament() != null
                        && stock.getMedicament().getIdMedicament() != null)
                .collect(Collectors.toMap(
                        stock -> stock.getMedicament().getIdMedicament(),
                        Function.identity(),
                        (a, b) -> a));

        for (Medicament medicament : medicaments) {
            Stock stock = stocksParMedicament.get(medicament.getIdMedicament());
            boolean disponible = stock != null && stock.getQuantiteStockDisponible() > 0;

            VBox carte = new VBox(10);
            carte.getStyleClass().add("medicine-card");
            carte.setAlignment(javafx.geometry.Pos.TOP_LEFT);

            Label nom = new Label(medicament.getNomMedicament());
            nom.getStyleClass().add("medicine-name");

            Label statut = new Label(disponible ? "Disponible" : "Rupture de stock");
            statut.getStyleClass().add(disponible ? "available" : "unavailable");

            Button boutonReserver = new Button(disponible ? "Ajouter au panier" : "Indisponible");
            boutonReserver.getStyleClass().add(disponible ? "reserve-button" : "disabled-button");
            boutonReserver.setDisable(!disponible);
            boutonReserver.setOnAction(e -> ajouterAuPanier(medicament));

            carte.getChildren().addAll(nom, statut, boutonReserver);
            conteneurMedicaments.getChildren().add(carte);
        }
    }


    private void ajouterAuPanier(Medicament medicament) {
        boolean estClientConnecte = SessionManager.estConnecte()
                && "Client".equals(SessionManager.getUtilisateurConnecte().getRole());
        if (!estClientConnecte) {
            new Alert(Alert.AlertType.INFORMATION, "Vous devez être connecté pour commander.").showAndWait();
            ouvrirConnexion();
            return;
        }
        for (Reservation ligne : panier) {
            if (ligne.getMedicament().getIdMedicament().equals(medicament.getIdMedicament())) {
                ligne.setQuantite(ligne.getQuantite() + 1);
                mettreAJourBoutonPanier();
                return;
            }
        }
        panier.add(new Reservation(medicament, (Client) SessionManager.getUtilisateurConnecte(), 1));
        mettreAJourBoutonPanier();
    }

    private void mettreAJourBoutonPanier() {
        boutonPanier.setText("Panier (" + panier.size() + ")");
    }

    @FXML
    private void ouvrirPanier() {
        Stage fenetre = new Stage();
        fenetre.initModality(Modality.APPLICATION_MODAL);
        fenetre.setTitle("Mon panier");

        VBox contenu = new VBox(12);
        contenu.setPadding(new Insets(20));

        if (panier.isEmpty()) {
            contenu.getChildren().add(new Label("Votre panier est vide."));
        } else {
            for (Reservation ligne : new ArrayList<>(panier)) {
                HBox rangee = new HBox(10);
                Label nom = new Label(ligne.getMedicament().getNomMedicament());
                HBox.setHgrow(nom, Priority.ALWAYS);
                TextField champQuantite = new TextField(String.valueOf(ligne.getQuantite()));
                champQuantite.setPrefWidth(50);
                champQuantite.textProperty().addListener((obs, ancien, nouveau) -> {
                    try {
                        int q = Integer.parseInt(nouveau);
                        if (q > 0) ligne.setQuantite(q);
                    } catch (NumberFormatException ignored) {}
                });
                Button retirer = new Button("Retirer");
                retirer.setOnAction(e -> {
                    panier.remove(ligne);
                    mettreAJourBoutonPanier();
                    fenetre.close();
                    ouvrirPanier(); // rouvre rafraîchi
                });
                rangee.getChildren().addAll(nom, champQuantite, retirer);
                contenu.getChildren().add(rangee);
            }
        }

        Button boutonValider = new Button("Valider ma demande");
        boutonValider.setDisable(panier.isEmpty());
        boutonValider.setMaxWidth(Double.MAX_VALUE);
        boutonValider.setOnAction(e -> {
            try {
                reservationService.creerDemande(new ArrayList<>(panier));
                new Alert(Alert.AlertType.INFORMATION, "Votre demande a été envoyée au pharmacien.").showAndWait();
                panier.clear();
                mettreAJourBoutonPanier();
                fenetre.close();
            } catch (DAOException ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait();
            }
        });

        ScrollPane zoneDefilement = new ScrollPane(contenu);
        zoneDefilement.setFitToWidth(true);
        zoneDefilement.setPrefHeight(200);
        HBox barreBouton = new HBox(boutonValider);
        barreBouton.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        VBox racine = new VBox(12, zoneDefilement, barreBouton);
        racine.setPadding(new Insets(20));
        fenetre.setScene(new Scene(racine, 420, 320));
        fenetre.setResizable(true);
        fenetre.showAndWait();
    }

    private void mettreAJourEtatConnexion() {
        boolean estClientConnecte = SessionManager.estConnecte()
                && "Client".equals(SessionManager.getUtilisateurConnecte().getRole());

        zoneNonConnecte.setVisible(!estClientConnecte);
        zoneNonConnecte.setManaged(!estClientConnecte);
        zoneConnecte.setVisible(estClientConnecte);
        zoneConnecte.setManaged(estClientConnecte);

        if (estClientConnecte) {
            Utilisateur client = SessionManager.getUtilisateurConnecte();
            labelBienvenue.setText("Bonjour, " + client.getPrenom());
        }
    }

    @FXML
    private void seDeconnecterClient() {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        Log.info("Déconnexion de l'espace public : "
                + (connecte != null ? connecte.getPrenom() + " " + connecte.getNom() : "?"));
        journalActiviteService.enregistrer("Déconnexion de l'espace public");
        SessionManager.deconnecter();
        panier.clear();
        mettreAJourBoutonPanier();
        mettreAJourEtatConnexion();
    }

    @FXML
    private void voirHistorique() {
        boolean estClientConnecte = SessionManager.estConnecte()
                && "Client".equals(SessionManager.getUtilisateurConnecte().getRole());
        if (!estClientConnecte) {
            new Alert(Alert.AlertType.INFORMATION, "Vous devez être connecté pour consulter votre historique.").showAndWait();
            return;
        }
        try {
            Parent root = SceneUtil.charger(SceneUtil.BASE_FXML + "historique.fxml");
            Stage fenetre = new Stage();
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.initOwner(SceneUtil.stageDe(zoneConnecte));
            fenetre.setTitle("Mon historique");
            fenetre.setScene(new Scene(root, 900, 620));
            fenetre.showAndWait();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Impossible d'ouvrir l'historique : " + e.getMessage()).showAndWait();
        }
    }
}
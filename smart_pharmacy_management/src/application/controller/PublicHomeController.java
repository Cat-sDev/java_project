package application.controller;

import application.exception.DAOException;
import application.model.*;
import application.service.CategorieService;
import application.service.MedicamentService;
import application.service.JournalActiviteService;
import application.service.StockService;
import application.util.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

public class PublicHomeController implements Initializable {

    @FXML private TextField txtRecherche;
    @FXML private ComboBox<Categorie> comboCategorie;
    @FXML private FlowPane conteneurMedicaments;
    @FXML private HBox zoneNonConnecte;
    @FXML private HBox zoneConnecte;
    @FXML private Label labelBienvenue;
    @FXML private Label labelNomPharmacie;
    @FXML private Label labelAdresse;
    @FXML private Label labelTelephone;
    @FXML private Label labelNombreMedicaments;
    @FXML private Button boutonPanier;
    @FXML private ComboBox<ParametresAffichage.TailleTexte> selecteurTailleTexte;

    private final JournalActiviteService journalActiviteService = new JournalActiviteService();
    private final StockService stockService = new StockService();
    private final CategorieService categorieService = new CategorieService();
    private final ObservableList<Reservation> panier = PanierClient.lignes();
    private final MedicamentService medicamentService = new MedicamentService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ParametresAffichage.configurerSelecteur(selecteurTailleTexte);
        initialiserInfosPharmacie();
        initialiserCategories();
        afficherMedicaments(medicamentService.trouverTous());
        mettreAJourEtatConnexion();
        mettreAJourBoutonPanier();
    }

    private void initialiserInfosPharmacie() {
        labelNomPharmacie.setText(PharmacyConfig.getNom());
        labelAdresse.setText(PharmacyConfig.getAdresse());
        labelTelephone.setText(PharmacyConfig.getTelephone());
    }

    private void initialiserCategories() {
        List<Categorie> choix = new ArrayList<>();
        choix.add(new Categorie(null, "Toutes les catégories"));
        try {
            choix.addAll(categorieService.trouverTous());
        } catch (DAOException e) {
            Log.erreur("Impossible de charger les catégories du catalogue : " + e.getMessage());
        }
        comboCategorie.setItems(FXCollections.observableArrayList(choix));
        comboCategorie.getSelectionModel().selectFirst();
        comboCategorie.valueProperty().addListener((obs, ancien, nouveau) -> rechercherMedicament());
    }


    @FXML
    private void ouvrirConnexion() {
        try {
            SceneUtil.afficher(SceneUtil.stageDe(zoneNonConnecte),
                    SceneUtil.BASE_FXML + "login.fxml", "Tawfekh Pharmacie - Connexion");
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors du chargement de la connexion : " + e.getMessage());
        }
    }


    @FXML
    private void focusRecherche() {
        txtRecherche.requestFocus();
    }

    @FXML
    private void rechercherMedicament() {
        String motCle = txtRecherche.getText();
        List<Medicament> resultats = new ArrayList<>(motCle == null || motCle.isBlank()
                ? medicamentService.trouverTous()
                : medicamentService.rechercherParNom(motCle));

        Categorie categorie = comboCategorie.getValue();
        if (categorie != null && categorie.getIdCategorie() != null) {
            resultats.removeIf(medicament -> medicament.getCategorieMedicament() == null
                    || !categorie.getIdCategorie().equals(medicament.getCategorieMedicament().getIdCategorie()));
        }
        afficherMedicaments(resultats);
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

        List<Medicament> visibles = medicaments.stream()
                .filter(medicament -> !medicamentService.estExpire(medicament))
                .filter(medicament -> "Libre".equals(medicament.getTypeVente()))
                .filter(medicament -> stockDisponible(medicament, stocksParMedicament))
                .toList();

        labelNombreMedicaments.setText(visibles.size() == 1
                ? "1 produit"
                : visibles.size() + " produits");

        if (visibles.isEmpty()) {
            Label vide = new Label("Aucun médicament en vente libre n'est disponible pour votre recherche.");
            vide.getStyleClass().add("hint-label");
            conteneurMedicaments.getChildren().add(vide);
            return;
        }

        for (Medicament medicament : visibles) {
            Stock stock = stocksParMedicament.get(medicament.getIdMedicament());
            boolean disponible = stock != null && stock.getQuantiteStockDisponible() > 0;

            VBox carte = new VBox(8);
            carte.getStyleClass().add("medicine-card");
            carte.setAlignment(javafx.geometry.Pos.TOP_LEFT);

            ImageView image = new ImageView(ImageStorage.charger(medicament.getImage()));
            image.setFitWidth(190);
            image.setFitHeight(130);
            image.setPreserveRatio(true);
            image.setSmooth(true);

            StackPane cadreImage = new StackPane(image);
            cadreImage.getStyleClass().add("medicine-image");
            cadreImage.setPrefSize(190, 130);

            Label nom = new Label(medicament.getNomMedicament());
            nom.getStyleClass().add("medicine-name");

            Label categorie = new Label(medicament.getCategorieMedicament() != null
                    ? medicament.getCategorieMedicament().getNomCategorie() : "Sans catégorie");
            categorie.getStyleClass().add("medicine-meta");

            Label prix = new Label(String.format(Locale.FRENCH, "%,.0f FCFA",
                    medicament.getPrixDeVenteMedicament()));
            prix.getStyleClass().add("medicine-price");

            Label typeVente = new Label("Ordonnance".equals(medicament.getTypeVente())
                    ? "Sur ordonnance" : "Vente libre");
            typeVente.getStyleClass().add("medicine-tag");

            Label statut = new Label(disponible ? "Disponible" : "Rupture de stock");
            statut.getStyleClass().add(disponible ? "available" : "unavailable");

            Button boutonReserver = new Button(disponible ? "Ajouter au panier" : "Indisponible");
            boutonReserver.getStyleClass().add(disponible ? "reserve-button" : "disabled-button");
            boutonReserver.setMaxWidth(Double.MAX_VALUE);
            boutonReserver.setDisable(!disponible);
            boutonReserver.setOnAction(e -> ajouterAuPanier(medicament));

            carte.getChildren().addAll(cadreImage, nom, categorie, prix, typeVente, statut, boutonReserver);
            conteneurMedicaments.getChildren().add(carte);
        }
    }


    private boolean stockDisponible(Medicament medicament, Map<Integer, Stock> stocksParMedicament) {
        Stock stock = stocksParMedicament.get(medicament.getIdMedicament());
        return stock != null && stock.getQuantiteStockDisponible() > 0;
    }

    private void ajouterAuPanier(Medicament medicament) {
        boolean estClientConnecte = SessionManager.estConnecte()
                && "Client".equals(SessionManager.getUtilisateurConnecte().getRole());
        if (!estClientConnecte) {
            AlertUtil.info("Vous devez être connecté pour commander.");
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
        int total = panier.stream().mapToInt(Reservation::getQuantite).sum();
        boutonPanier.setText("Panier (" + total + ")");
    }

    @FXML
    private void ouvrirPanier() {
        PanierDialog.ouvrir(SceneUtil.stageDe(zoneConnecte), this::mettreAJourBoutonPanier);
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
    private void ouvrirMonEspace() {
        boolean estClientConnecte = SessionManager.estConnecte()
                && "Client".equals(SessionManager.getUtilisateurConnecte().getRole());
        if (!estClientConnecte) {
            AlertUtil.info("Vous devez être connecté pour accéder à votre espace.");
            return;
        }
        try {
            SceneUtil.afficher(SceneUtil.stageDe(conteneurMedicaments),
                    SceneUtil.BASE_FXML + "main_layout.fxml", "Tawfekh Pharmacie - Mon espace");
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir votre espace : " + e.getMessage());
        }
    }
}
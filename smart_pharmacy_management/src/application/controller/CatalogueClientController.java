package application.controller;

import application.exception.DAOException;
import application.model.Categorie;
import application.model.Client;
import application.model.Medicament;
import application.model.Reservation;
import application.model.Stock;
import application.service.CategorieService;
import application.service.MedicamentService;
import application.service.StockService;
import application.util.AccessControl;
import application.util.AlertUtil;
import application.util.ImageStorage;
import application.util.Log;
import application.util.OrdonnanceDialog;
import application.util.PanierClient;
import application.util.PanierDialog;
import application.util.Permission;
import application.util.SceneUtil;
import application.util.SessionManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CatalogueClientController implements Initializable {

    @FXML private TextField txtRecherche;
    @FXML private ComboBox<Categorie> comboCategorie;
    @FXML private FlowPane conteneurMedicaments;
    @FXML private Label labelNombreMedicaments;
    @FXML private Button boutonPanier;

    private final MedicamentService medicamentService = new MedicamentService();
    private final CategorieService categorieService = new CategorieService();
    private final StockService stockService = new StockService();
    private final ObservableList<Reservation> panier = PanierClient.lignes();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_MEDICAMENT);
        initialiserCategories();
        afficherMedicaments(medicamentService.trouverTous());
        mettreAJourBoutonPanier();
    }

    private void initialiserCategories() {
        List<Categorie> choix = new ArrayList<>();
        choix.add(new Categorie(null, "Toutes les catégories"));
        try {
            choix.addAll(categorieService.trouverTous());
        } catch (DAOException e) {
            Log.erreur("Impossible de charger les catégories du catalogue client : " + e.getMessage());
        }
        comboCategorie.setItems(FXCollections.observableArrayList(choix));
        comboCategorie.getSelectionModel().selectFirst();
        comboCategorie.valueProperty().addListener((obs, ancien, nouveau) -> rechercherMedicament());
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
                .toList();

        labelNombreMedicaments.setText(visibles.size() == 1
                ? "1 produit"
                : visibles.size() + " produits");

        if (visibles.isEmpty()) {
            Label vide = new Label("Aucun médicament ne correspond à votre recherche.");
            vide.getStyleClass().add("hint-label");
            conteneurMedicaments.getChildren().add(vide);
            return;
        }

        for (Medicament medicament : visibles) {
            Stock stock = stocksParMedicament.get(medicament.getIdMedicament());
            boolean disponible = stock != null && stock.getQuantiteStockDisponible() > 0;

            VBox carte = new VBox(8);
            carte.getStyleClass().add("medicine-card");
            carte.setAlignment(Pos.TOP_LEFT);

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

    private void ajouterAuPanier(Medicament medicament) {
        if (!SessionManager.estConnecte()
                || !(SessionManager.getUtilisateurConnecte() instanceof Client client)) {
            AlertUtil.erreur("Vous devez être connecté en tant que client pour commander.");
            return;
        }
        for (Reservation ligne : panier) {
            if (ligne.getMedicament().getIdMedicament().equals(medicament.getIdMedicament())) {
                ligne.setQuantite(ligne.getQuantite() + 1);
                mettreAJourBoutonPanier();
                return;
            }
        }
        panier.add(new Reservation(medicament, client, 1));
        mettreAJourBoutonPanier();
    }

    private void mettreAJourBoutonPanier() {
        int total = panier.stream().mapToInt(Reservation::getQuantite).sum();
        boutonPanier.setText("Panier (" + total + ")");
    }

    @FXML
    private void ouvrirPanier() {
        PanierDialog.ouvrir(SceneUtil.stageDe(boutonPanier), this::mettreAJourBoutonPanier);
    }

    @FXML
    private void envoyerOrdonnance() {
        OrdonnanceDialog.envoyer(SceneUtil.stageDe(boutonPanier), null);
    }
}

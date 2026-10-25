package application.controller;

import application.exception.DAOException;
import application.model.*;
import application.service.CategorieService;
import application.service.MedicamentService;
import application.service.JournalActiviteService;
import application.service.ReservationService;
import application.service.StockService;
import application.util.*;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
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

    private final ReservationService reservationService = new ReservationService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();
    private final StockService stockService = new StockService();
    private final CategorieService categorieService = new CategorieService();
    private final ObservableList<Reservation> panier = PanierClient.lignes();
    private final MedicamentService medicamentService = new MedicamentService();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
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
                    SceneUtil.BASE_FXML + "login.fxml", "Connexion");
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

        Map<Integer, Stock> stocksParMedicament = stockService.trouverTous().stream()
                .filter(stock -> stock.getMedicament() != null
                        && stock.getMedicament().getIdMedicament() != null)
                .collect(Collectors.toMap(
                        stock -> stock.getMedicament().getIdMedicament(),
                        Function.identity(),
                        (a, b) -> a));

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
            boutonReserver.setDisable(!disponible);
            boutonReserver.setOnAction(e -> ajouterAuPanier(medicament));

            carte.getChildren().addAll(cadreImage, nom, categorie, prix, typeVente, statut, boutonReserver);
            conteneurMedicaments.getChildren().add(carte);
        }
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
        Stage fenetre = new Stage();
        fenetre.initOwner(SceneUtil.stageDe(zoneConnecte));
        fenetre.initModality(Modality.APPLICATION_MODAL);
        fenetre.setTitle("Mon panier");

        VBox contenu = new VBox(12);
        contenu.setPadding(new Insets(20));

        Label total = new Label();
        total.getStyleClass().add("medicine-price");
        Runnable majTotal = () -> total.setText("Total : " + String.format(Locale.FRENCH, "%,.0f FCFA",
                panier.stream()
                        .mapToDouble(ligne -> ligne.getMedicament().getPrixDeVenteMedicament() * ligne.getQuantite())
                        .sum()));

        if (panier.isEmpty()) {
            contenu.getChildren().add(new Label("Votre panier est vide."));
        } else {
            for (Reservation ligne : new ArrayList<>(panier)) {
                HBox rangee = new HBox(10);
                Label nom = new Label(ligne.getMedicament().getNomMedicament());
                HBox.setHgrow(nom, Priority.ALWAYS);
                TextField champQuantite = new TextField(String.valueOf(ligne.getQuantite()));
                champQuantite.setPrefWidth(60);
                champQuantite.setTextFormatter(new TextFormatter<>(change ->
                        change.getControlNewText().matches("\\d{0,4}") ? change : null));
                champQuantite.textProperty().addListener((obs, ancien, nouveau) -> {
                    try {
                        int quantite = Integer.parseInt(nouveau);
                        if (quantite > 0) {
                            ligne.setQuantite(quantite);
                            mettreAJourBoutonPanier();
                            majTotal.run();
                        }
                    } catch (NumberFormatException ignored) {
                    }
                });
                Button retirer = new Button("Retirer");
                retirer.getStyleClass().add("btn-secondary");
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
        majTotal.run();

        ObjectProperty<File> ordonnance = new SimpleObjectProperty<>();
        VBox sectionOrdonnance = new VBox(6);
        if (!panier.isEmpty()) {
            boolean ordonnanceRequise = panier.stream()
                    .anyMatch(ligne -> "Ordonnance".equals(ligne.getMedicament().getTypeVente()));
            Label consigne = new Label(ordonnanceRequise
                    ? "Ordonnance obligatoire (PDF, JPG ou PNG, 5 Mo max)"
                    : "Ordonnance (facultative) — PDF, JPG ou PNG, 5 Mo max");
            consigne.getStyleClass().add("field-label");
            Label nomFichier = new Label("Aucun fichier sélectionné");
            nomFichier.getStyleClass().add("hint-label");
            Button choisir = new Button("Choisir un fichier");
            choisir.getStyleClass().add("btn-secondary");
            Button retirerFichier = new Button("Retirer le fichier");
            retirerFichier.getStyleClass().add("btn-secondary");
            retirerFichier.setDisable(true);

            FileChooser selecteur = new FileChooser();
            selecteur.setTitle("Choisir l'ordonnance");
            selecteur.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Ordonnances (PDF, JPG, PNG)",
                            "*.pdf", "*.jpg", "*.jpeg", "*.png"),
                    new FileChooser.ExtensionFilter("Tous les fichiers", "*.*"));
            choisir.setOnAction(e -> {
                File fichier = selecteur.showOpenDialog(fenetre);
                if (fichier != null) {
                    ordonnance.set(fichier);
                    nomFichier.setText(fichier.getName());
                    retirerFichier.setDisable(false);
                }
            });
            retirerFichier.setOnAction(e -> {
                ordonnance.set(null);
                nomFichier.setText("Aucun fichier sélectionné");
                retirerFichier.setDisable(true);
            });
            sectionOrdonnance.getChildren().addAll(consigne, nomFichier,
                    new HBox(8, choisir, retirerFichier));
        }

        Button boutonValider = new Button("Valider ma demande");
        boutonValider.getStyleClass().add("btn-primary");
        boutonValider.setDisable(panier.isEmpty());
        boutonValider.setMaxWidth(Double.MAX_VALUE);
        boutonValider.setOnAction(e -> {
            try {
                reservationService.creerDemande(new ArrayList<>(panier), ordonnance.get());
                AlertUtil.info("Votre demande a été envoyée au pharmacien.");
                panier.clear();
                mettreAJourBoutonPanier();
                fenetre.close();
            } catch (DAOException ex) {
                AlertUtil.erreur(ex.getMessage());
            }
        });

        ScrollPane zoneDefilement = new ScrollPane(contenu);
        zoneDefilement.setFitToWidth(true);
        zoneDefilement.setPrefHeight(200);
        HBox barreBouton = new HBox(boutonValider);
        barreBouton.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        VBox racine = new VBox(12, zoneDefilement, sectionOrdonnance, total, barreBouton);
        racine.setPadding(new Insets(20));
        Scene scene = new Scene(racine, 480, 500);
        SceneUtil.appliquerCss(racine, SceneUtil.BASE_FXML + "public_home.fxml");
        SceneUtil.appliquerCss(scene, SceneUtil.BASE_FXML + "public_home.fxml");
        fenetre.setScene(scene);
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
    private void ouvrirMonEspace() {
        boolean estClientConnecte = SessionManager.estConnecte()
                && "Client".equals(SessionManager.getUtilisateurConnecte().getRole());
        if (!estClientConnecte) {
            AlertUtil.info("Vous devez être connecté pour accéder à votre espace.");
            return;
        }
        try {
            SceneUtil.afficher(SceneUtil.stageDe(zoneConnecte),
                    SceneUtil.BASE_FXML + "main_layout.fxml", "Mon espace");
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir votre espace : " + e.getMessage());
        }
    }
}
package application.controller;

import application.exception.DAOException;
import application.model.Categorie;
import application.model.Medicament;
import application.service.CategorieService;
import application.service.MedicamentService;
import application.service.StockService;
import application.util.AlertUtil;
import application.util.ImageStorage;
import application.util.SceneUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.stream.Collectors;

public class MedicamentController implements Initializable {


    @FXML private TextField champRecherche;
    @FXML private ComboBox<String> comboFiltre;
    @FXML private Label alerteLabel;
    @FXML private VBox conteneurCategories;
    @FXML private TableView<Medicament> tableMedicaments;
    @FXML private TableColumn<Medicament, String> colImage;
    @FXML private TableColumn<Medicament, String> colNom;
    @FXML private TableColumn<Medicament, String> colCategorie;
    @FXML private TableColumn<Medicament, String> colFournisseur;
    @FXML private TableColumn<Medicament, Number> colPrixAchat;
    @FXML private TableColumn<Medicament, Number> colPrixVente;
    @FXML private TableColumn<Medicament, String> colExpiration;
    @FXML private TableColumn<Medicament, String> colStatut;
    @FXML private TableColumn<Medicament, Void> colActions;

    private static String rechercheInitiale;
    private static String categorieInitiale;

    private final MedicamentService medicamentService = new MedicamentService();
    private final CategorieService categorieService = new CategorieService();
    private final StockService stockService = new StockService();
    private final ObservableList<Medicament> donnees = FXCollections.observableArrayList();
    private final List<Categorie> categories = new ArrayList<>();
    private List<Medicament> tousLesMedicaments = new ArrayList<>();
    private Integer categorieSelectionneeId;
    private String motCle;

    public static void demanderRecherche(String nomMedicament) {
        rechercheInitiale = nomMedicament;
        categorieInitiale = null;
    }

    public static void demanderFiltreCategorie(String nomCategorie) {
        categorieInitiale = nomCategorie;
        rechercheInitiale = null;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        String recherche = rechercheInitiale;
        String categorie = categorieInitiale;
        rechercheInitiale = null;
        categorieInitiale = null;

        configurerColonnes();
        comboFiltre.setItems(FXCollections.observableArrayList(
                "Tous", "Disponibles", "En rupture", "Bientôt expirés", "Expirés"));
        comboFiltre.getSelectionModel().selectFirst();

        if (recherche != null) {
            champRecherche.setText(recherche);
            motCle = recherche;
        }

        comboFiltre.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltre());
        chargerDonnees();

        if (categorie != null) {
            categories.stream()
                    .filter(c -> categorie.equals(c.getNomCategorie()))
                    .findFirst()
                    .ifPresent(c -> {
                        categorieSelectionneeId = c.getIdCategorie();
                        afficherCategories();
                        appliquerFiltre();
                    });
        }
    }

    private void configurerColonnes() {
        colImage.setCellValueFactory(new PropertyValueFactory<>("image"));
        colImage.setCellFactory(colonne -> new TableCell<Medicament, String>() {
            private final ImageView vignette = new ImageView();

            {
                vignette.setFitWidth(42);
                vignette.setFitHeight(42);
                vignette.setPreserveRatio(true);
                vignette.setSmooth(true);
            }

            @Override
            protected void updateItem(String image, boolean empty) {
                super.updateItem(image, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    vignette.setImage(ImageStorage.charger(image));
                    setGraphic(vignette);
                }
            }
        });

        colNom.setCellValueFactory(new PropertyValueFactory<>("nomMedicament"));
        colPrixAchat.setCellValueFactory(new PropertyValueFactory<>("prixDAchatMedicament"));
        colPrixVente.setCellValueFactory(new PropertyValueFactory<>("prixDeVenteMedicament"));


        colCategorie.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getCategorieMedicament() != null
                        ? data.getValue().getCategorieMedicament().getNomCategorie() : ""));

        colFournisseur.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getFournisseurMedicament() != null
                        ? data.getValue().getFournisseurMedicament().getNomEntrepriseFournisseur() : ""));

        colExpiration.setCellValueFactory(data -> new SimpleStringProperty(
                String.valueOf(data.getValue().getDateDExpirationMedicament())));


        colStatut.setCellValueFactory(data -> new SimpleStringProperty(
                medicamentService.niveauExpiration(data.getValue())));
        colStatut.setCellFactory(colonne -> new TableCell<Medicament, String>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setGraphic(null);
                    return;
                }
                badge.setText(statut);
                badge.getStyleClass().setAll("badge", classeStatut(statut));
                setGraphic(badge);
            }
        });

        ajouterColonneActions();
        tableMedicaments.setItems(donnees);
    }

    private String classeStatut(String statut) {
        return switch (statut) {
            case "Expiré" -> "badge-danger";
            case "Expiration proche" -> "badge-warning";
            default -> "badge-success";
        };
    }

    private void ajouterColonneActions() {
        colActions.setCellFactory(colonne -> new TableCell<Medicament, Void>() {
            private final Button btnModifier = new Button();
            private final Button btnSupprimer = new Button();
            private final HBox conteneur = new HBox(6, btnModifier, btnSupprimer);

            {
                conteneur.getStyleClass().add("table-actions");

                SVGPath iconeModifier = new SVGPath();
                iconeModifier.setContent("M4 20h4L18 10l-4-4L4 16v4z M14 6l4 4");
                iconeModifier.getStyleClass().add("button-glyph-secondary");
                btnModifier.setGraphic(iconeModifier);
                btnModifier.setTooltip(new Tooltip("Modifier"));
                btnModifier.setAccessibleText("Modifier le médicament");
                btnModifier.getStyleClass().addAll("btn-secondary", "btn-small");

                SVGPath iconeSupprimer = new SVGPath();
                iconeSupprimer.setContent("M4 7h16 M9 7V5h6v2 M7 7l1 13h8l1-13 M10 11v5 M14 11v5");
                iconeSupprimer.getStyleClass().add("button-glyph-danger");
                btnSupprimer.setGraphic(iconeSupprimer);
                btnSupprimer.setTooltip(new Tooltip("Supprimer"));
                btnSupprimer.setAccessibleText("Supprimer le médicament");
                btnSupprimer.getStyleClass().addAll("btn-danger", "btn-small");

                btnModifier.setOnAction(e -> ouvrirFormulaire(getTableView().getItems().get(getIndex())));
                btnSupprimer.setOnAction(e -> supprimer(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : conteneur);
            }
        });
    }

    private void chargerDonnees() {
        tousLesMedicaments = medicamentService.trouverTous();
        categories.clear();
        categories.addAll(categorieService.trouverTous());

        if (categorieSelectionneeId != null
                && categories.stream().noneMatch(c -> categorieSelectionneeId.equals(c.getIdCategorie()))) {
            categorieSelectionneeId = null;
        }

        afficherCategories();
        appliquerFiltre();
        mettreAJourAlerte();
    }

    private void afficherCategories() {
        conteneurCategories.getChildren().clear();
        conteneurCategories.getChildren().add(
                creerCarteCategorie(null, "Toutes", tousLesMedicaments.size()));

        for (Categorie categorie : categories) {
            conteneurCategories.getChildren().add(
                    creerCarteCategorie(categorie, categorie.getNomCategorie(),
                            compterMedicaments(categorie.getIdCategorie())));
        }
    }

    private Node creerCarteCategorie(Categorie categorie, String nom, int nombre) {
        boolean toutes = categorie == null;
        boolean active = toutes
                ? categorieSelectionneeId == null
                : categorieSelectionneeId != null
                        && categorieSelectionneeId.equals(categorie.getIdCategorie());

        Label nomLabel = new Label(nom);
        nomLabel.getStyleClass().add("category-card-name");
        nomLabel.setWrapText(true);

        Label compteurLabel = new Label(nombre + (nombre <= 1 ? " médicament" : " médicaments"));
        compteurLabel.getStyleClass().add("category-card-count");

        VBox informations = new VBox(2, nomLabel, compteurLabel);
        HBox.setHgrow(informations, Priority.ALWAYS);

        HBox carte = new HBox(8, informations);
        carte.setAlignment(Pos.CENTER_LEFT);
        carte.setMaxWidth(Double.MAX_VALUE);
        carte.getStyleClass().add("category-card");
        if (active) {
            carte.getStyleClass().add("category-card-active");
        }

        if (!toutes) {
            Button btnModifier = boutonActionCategorie(
                    "M4 20h4L18 10l-4-4L4 16v4z M14 6l4 4",
                    "Modifier la catégorie", "btn-secondary", "button-glyph-secondary");
            btnModifier.setOnAction(e -> ouvrirModificationCategorie(categorie));

            Button btnSupprimer = boutonActionCategorie(
                    "M4 7h16 M9 7V5h6v2 M7 7l1 13h8l1-13 M10 11v5 M14 11v5",
                    "Supprimer la catégorie", "btn-danger", "button-glyph-danger");
            btnSupprimer.setOnAction(e -> supprimerCategorie(categorie));

            HBox actions = new HBox(4, btnModifier, btnSupprimer);
            actions.getStyleClass().add("category-card-actions");
            actions.setOnMouseClicked(Event::consume);
            carte.getChildren().add(actions);
        }

        carte.setOnMouseClicked(e -> {
            categorieSelectionneeId = toutes ? null : categorie.getIdCategorie();
            afficherCategories();
            appliquerFiltre();
        });
        return carte;
    }

    private Button boutonActionCategorie(String contenuIcone, String infobulle,
                                         String styleBouton, String styleIcone) {
        SVGPath icone = new SVGPath();
        icone.setContent(contenuIcone);
        icone.getStyleClass().add(styleIcone);

        Button bouton = new Button();
        bouton.setGraphic(icone);
        bouton.setTooltip(new Tooltip(infobulle));
        bouton.setAccessibleText(infobulle);
        bouton.getStyleClass().addAll(styleBouton, "btn-small");
        return bouton;
    }

    private int compterMedicaments(Integer idCategorie) {
        return (int) tousLesMedicaments.stream()
                .filter(m -> m.getCategorieMedicament() != null
                        && idCategorie.equals(m.getCategorieMedicament().getIdCategorie()))
                .count();
    }

    // Source de vérité : tousLesMedicaments (chargés une seule fois). Le filtre de la
    // ComboBox, la catégorie sélectionnée puis le mot-clé ne font qu'y appliquer une rétention.
    private void appliquerFiltre() {
        List<Medicament> resultat = new ArrayList<>(tousLesMedicaments);
        String filtre = comboFiltre.getValue();
        if (filtre != null) {
            switch (filtre) {
                case "Expirés" -> conserverParIds(resultat, medicamentService.trouverExpires());
                case "Bientôt expirés" -> conserverParIds(resultat, medicamentService.trouverExpirationProcheValide());
                case "En rupture" -> {
                    Set<Integer> disponibles = idsAvecStockDisponible();
                    resultat.removeIf(m -> disponibles.contains(m.getIdMedicament()));
                }
                case "Disponibles" -> {
                    // Un produit périmé n'est pas vendable même s'il reste du stock :
                    // « Disponibles » ne liste que les produits en stock et non expirés.
                    Set<Integer> disponibles = idsAvecStockDisponible();
                    resultat.removeIf(m -> !disponibles.contains(m.getIdMedicament())
                            || medicamentService.estExpire(m));
                }
            }
        }
        if (categorieSelectionneeId != null) {
            resultat.removeIf(m -> m.getCategorieMedicament() == null
                    || !categorieSelectionneeId.equals(m.getCategorieMedicament().getIdCategorie()));
        }
        if (motCle != null && !motCle.isBlank()) {
            resultat.removeIf(m -> m.getNomMedicament() == null
                    || !m.getNomMedicament().toLowerCase().contains(motCle.toLowerCase()));
        }
        donnees.setAll(resultat);
    }

    // Comparaison par identifiant : les objets renvoyés par une requête distincte
    // ne sont pas les mêmes instances que ceux chargés dans tousLesMedicaments.
    private void conserverParIds(List<Medicament> resultat, List<Medicament> selection) {
        Set<Integer> ids = selection.stream()
                .map(Medicament::getIdMedicament)
                .collect(Collectors.toSet());
        resultat.removeIf(m -> !ids.contains(m.getIdMedicament()));
    }

    // Un médicament sans ligne de stock est lui aussi indisponible : il ne doit
    // donc apparaître ni dans "Disponibles" ni être oublié par "En rupture".
    private Set<Integer> idsAvecStockDisponible() {
        return stockService.trouverTous().stream()
                .filter(s -> s.getQuantiteStockDisponible() > 0)
                .map(s -> s.getMedicament().getIdMedicament())
                .collect(Collectors.toSet());
    }

    private void mettreAJourAlerte() {
        // « proches de l'expiration » exclut les produits déjà périmés : sinon
        // un même médicament était compté dans les deux totaux.
        int nb = medicamentService.trouverExpirationProcheValide().size();
        int expires = medicamentService.trouverExpires().size();
        if (nb == 0 && expires == 0) {
            alerteLabel.setText("Aucune alerte d'expiration pour le moment.");
        } else if (nb == 0) {
            alerteLabel.setText(expires + " médicament(s) expiré(s) à retirer du stock.");
        } else if (expires == 0) {
            alerteLabel.setText(nb + " médicament(s) proche(s) de l'expiration (moins de 30 jours).");
        } else {
            alerteLabel.setText(expires + " expiré(s), " + nb + " proche(s) de l'expiration.");
        }
    }

    @FXML
    private void ouvrirAjoutCategorie() {
        AlertUtil.saisieTexte("Ajouter une catégorie", "Nom de la catégorie :", null)
                .ifPresent(nom -> {
                    try {
                        Categorie categorie = new Categorie();
                        categorie.setNomCategorie(nom.trim());
                        categorieService.ajouter(categorie);
                        chargerDonnees();
                    } catch (DAOException e) {
                        afficherErreur(e.getMessage());
                    }
                });
    }

    private void ouvrirModificationCategorie(Categorie categorie) {
        AlertUtil.saisieTexte("Modifier la catégorie", "Nouveau nom :", categorie.getNomCategorie())
                .ifPresent(nouveauNom -> {
                    try {
                        categorie.setNomCategorie(nouveauNom.trim());
                        categorieService.modifier(categorie);
                        chargerDonnees();
                    } catch (DAOException e) {
                        afficherErreur(e.getMessage());
                    }
                });
    }

    private void supprimerCategorie(Categorie categorie) {
        boolean confirme = AlertUtil.confirmer(
                "Supprimer la catégorie \"" + categorie.getNomCategorie() + "\" ?");
        if (confirme) {
            try {
                categorieService.supprimer(categorie.getIdCategorie());
                if (categorie.getIdCategorie().equals(categorieSelectionneeId)) {
                    categorieSelectionneeId = null;
                }
                chargerDonnees();
            } catch (DAOException e) {
                afficherErreur(e.getMessage());
            }
        }
    }

    @FXML
    private void rechercher() {
        motCle = champRecherche.getText();
        appliquerFiltre();
        mettreAJourAlerte();
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    private void ouvrirFormulaire(Medicament medicamentAModifier) {
        try {
            String cheminFxml = SceneUtil.BASE_FXML + "medicamentForm.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();
            SceneUtil.appliquerCss(root, cheminFxml);

            MedicamentFormController formController = loader.getController();
            formController.initialiser(medicamentAModifier, this::chargerDonnees);

            ScrollPane zone = new ScrollPane(root);
            zone.setFitToWidth(true);
            zone.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            zone.getStyleClass().add("main-scroll");

            String titre = medicamentAModifier == null
                    ? "Ajouter un médicament" : "Modifier le médicament";
            Stage fenetre = SceneUtil.fenetreModale(zone, cheminFxml, titre,
                    tableMedicaments.getScene().getWindow(), 700, 700);
            fenetre.showAndWait();
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de l'ouverture du formulaire : " + e.getMessage());
        }
    }

    private void supprimer(Medicament medicament) {
        boolean confirme = AlertUtil.confirmer(
                "Supprimer définitivement " + medicament.getNomMedicament() + " ?");
        if (confirme) {
            try {
                medicamentService.supprimer(medicament.getIdMedicament());
                ImageStorage.supprimer(medicament.getImage());
                chargerDonnees();
            } catch (Exception e) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }

    private void afficherErreur(String message) {
        AlertUtil.erreur(message);
    }
}
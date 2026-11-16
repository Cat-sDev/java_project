package application.controller;

import application.exception.DAOException;
import application.model.Categorie;
import application.model.Client;
import application.model.DetailVente;
import application.model.Medicament;
import application.model.Ordonnance;
import application.model.Paiement;
import application.model.Reservation;
import application.model.ResumeDemandesClient;
import application.model.Stock;
import application.model.Vente;
import application.service.CategorieService;
import application.service.ClientService;
import application.service.MedicamentService;
import application.service.OrdonnanceService;
import application.service.PaiementService;
import application.service.ReservationService;
import application.service.StockService;
import application.service.SuiviDemandes;
import application.service.VenteService;

import application.util.AccessControl;
import application.util.AlertUtil;
import application.util.DelaiReservation;
import application.util.FichierUtil;
import application.util.Log;
import application.util.Permission;
import application.util.SceneUtil;
import application.util.SessionManager;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.converter.IntegerStringConverter;

import java.net.URL;
import java.nio.file.Path;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.ResourceBundle;

public class VenteController implements Initializable {

    private static final String FILTRE_TOUTES = "Toutes";
    private static final String FILTRE_A_CONFIRMER = "À confirmer";
    private static final String FILTRE_A_VENDRE = "À vendre";
    private static final int AJOUT_RAPIDE_TAILLE = 5;
    private static final int MAX_SUGGESTIONS = 60;
    private static final int MAX_RESULTATS_CLIENT = 20;

    @FXML private Label labelNumeroVente;
    @FXML private Label labelClientCourant;
    @FXML private TextField champRechercheClient;
    @FXML private ComboBox<Categorie> comboCategorie;
    @FXML private Button boutonAjouter;
    @FXML private HBox conteneurAjoutRapide;

    // NOUVEAU : la file des demandes
    @FXML private ComboBox<String> comboFiltre;
    @FXML private TableView<ResumeDemandesClient> tableFile;
    @FXML private TableColumn<ResumeDemandesClient, String> colFileClient;
    @FXML private TableColumn<ResumeDemandesClient, Number> colFileEnAttente;
    @FXML private TableColumn<ResumeDemandesClient, Number> colFileConfirmees;
    @FXML private TableColumn<ResumeDemandesClient, String> colFileDepuis;
    @FXML private TableColumn<ResumeDemandesClient, String> colFileDelai;
    @FXML private Button boutonTraiter;

    @FXML private VBox panneauDemandes;
    @FXML private TableView<Reservation> tableDemandes;
    @FXML private TableColumn<Reservation, String> colDemandeNumero;
    @FXML private TableColumn<Reservation, String> colDemandeMedicament;
    @FXML private TableColumn<Reservation, String> colDemandeType;
    @FXML private TableColumn<Reservation, Number> colDemandeQuantite;
    @FXML private TableColumn<Reservation, String> colDemandeDate;
    @FXML private TableColumn<Reservation, String> colDemandeDelai;
    @FXML private Button boutonVoirOrdonnance;
    @FXML private Button boutonConfirmer;
    @FXML private Button boutonRefuser;

    @FXML private TextField champRechercheMedicament;
    @FXML private TableView<LignePanier> tablePanier;
    @FXML private TableColumn<LignePanier, String> colMedicament;
    @FXML private TableColumn<LignePanier, String> colOrigine;
    @FXML private TableColumn<LignePanier, String> colPaiement;
    @FXML private TableColumn<LignePanier, Number> colStockDisponible;
    @FXML private TableColumn<LignePanier, Number> colPrixUnitaire;
    @FXML private TableColumn<LignePanier, Integer> colQuantite;
    @FXML private TableColumn<LignePanier, Number> colSousTotal;
    @FXML private TableColumn<LignePanier, Void> colOrdonnance;
    @FXML private TableColumn<LignePanier, Void> colSupprimer;
    @FXML private Label labelTotal;
    @FXML private Button boutonValider;

    private final ClientService clientService = new ClientService();
    private final MedicamentService medicamentService = new MedicamentService();
    private final CategorieService categorieService = new CategorieService();
    private final StockService stockService = new StockService();
    private final ReservationService reservationService = new ReservationService();
    private final OrdonnanceService ordonnanceService = new OrdonnanceService();
    private final VenteService venteService = new VenteService();
    private final PaiementService paiementService = new PaiementService();

    private final ObservableList<Reservation> demandesEnAttente = FXCollections.observableArrayList();
    private final ObservableList<LignePanier> panier = FXCollections.observableArrayList();
    private final List<Reservation> demandesConfirmeesChargees = new ArrayList<>();

    private final List<Medicament> catalogue = new ArrayList<>();
    private final List<Medicament> medicamentsPopulaires = new ArrayList<>();
    private final Map<Integer, Integer> stockParMedicament = new HashMap<>();
    private final ObservableList<Medicament> suggestions = FXCollections.observableArrayList();
    private final Popup popupSuggestions = new Popup();
    private final VBox contenuPopupSuggestions = new VBox(6);
    private final ListView<Medicament> listeSuggestions = new ListView<>();
    private final Spinner<Integer> spinnerQuantiteSuggestion = new Spinner<>();
    private final Label labelDisponibiliteSuggestion = new Label("Sélectionnez un médicament");
    private final Button boutonAjouterSuggestion = new Button("Ajouter au panier");

    private final ObjectProperty<Client> clientCourant = new SimpleObjectProperty<>();
    private final ObservableList<Client> clientsTrouves = FXCollections.observableArrayList();
    private final Popup popupClients = new Popup();
    private final VBox contenuPopupClients = new VBox(6);
    private final ListView<Client> listeClients = new ListView<>();
    private final PauseTransition delaiRechercheClient = new PauseTransition(Duration.millis(250));
    private boolean majChampClientAutomatique;
    private boolean conserverPanierAuChangementClient;
    private final Timeline rafraichissementDelais =
            new Timeline(new KeyFrame(Duration.seconds(30), e -> rafraichirDelais()));

    // NOUVEAU : vue filtrée de la liste partagée alimentée par SuiviDemandes.
    private final FilteredList<ResumeDemandesClient> fileFiltree =
            new FilteredList<>(SuiviDemandes.getResumes());

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        clientCourant.addListener((obs, ancien, nouveau) -> changerDeClient());

        initialiserRechercheClient();
        initialiserAutocompletion();
        initialiserCategories();
        chargerDonneesVente();

        configurerFile();
        configurerTableDemandes();
        configurerColonnesPanier();
        tableDemandes.setItems(demandesEnAttente);
        tablePanier.setItems(panier);

        // NOUVEAU : le panneau des demandes n'apparaît que s'il y a quelque chose à traiter.
        panneauDemandes.visibleProperty().bind(Bindings.isNotEmpty(demandesEnAttente));
        panneauDemandes.managedProperty().bind(panneauDemandes.visibleProperty());

        // La vente ne peut être validée qu'avec un client et au moins une ligne au panier.
        boutonValider.disableProperty().bind(
                Bindings.isNull(clientCourant).or(Bindings.isEmpty(panier)));

        rafraichissementDelais.setCycleCount(Timeline.INDEFINITE);
        tableDemandes.sceneProperty().addListener((obs, ancienne, nouvelle) -> {
            if (nouvelle == null) {
                rafraichissementDelais.stop();
            } else {
                rafraichissementDelais.play();
            }
        });
    }

    private void initialiserRechercheClient() {
        listeClients.setItems(clientsTrouves);
        listeClients.setFixedCellSize(56);
        listeClients.getStyleClass().add("autocomplete-list");
        listeClients.setPlaceholder(new Label("Aucun client ne correspond à la recherche."));
        listeClients.setCellFactory(colonne -> new ListCell<>() {
            private final Label nom = new Label();
            private final Label details = new Label();
            private final Label badge = new Label("Suspendu");
            private final HBox contenu;

            {
                nom.getStyleClass().add("autocomplete-name");
                details.getStyleClass().add("autocomplete-meta");
                badge.getStyleClass().addAll("badge", "badge-danger");
                VBox textes = new VBox(2, nom, details);
                HBox.setHgrow(textes, Priority.ALWAYS);
                contenu = new HBox(10, textes);
                contenu.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Client client, boolean vide) {
                super.updateItem(client, vide);
                if (vide || client == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                nom.setText(nomComplet(client).trim());
                List<String> informations = new ArrayList<>();
                if (client.getTelephone() != null && !client.getTelephone().isBlank()) {
                    informations.add(client.getTelephone());
                }
                if (client.getEmail() != null && !client.getEmail().isBlank()) {
                    informations.add(client.getEmail());
                }
                details.setText(String.join(" · ", informations));
                contenu.getChildren().remove(badge);
                if (client.isSuspendu()) {
                    contenu.getChildren().add(badge);
                }
                setText(null);
                setGraphic(contenu);
            }
        });
        listeClients.setOnMouseClicked(evenement -> {
            Client client = listeClients.getSelectionModel().getSelectedItem();
            if (client != null) {
                selectionnerClient(client);
            }
        });
        listeClients.addEventFilter(KeyEvent.KEY_PRESSED, evenement -> {
            if (evenement.getCode() == KeyCode.ENTER) {
                Client client = listeClients.getSelectionModel().getSelectedItem();
                if (client == null && !clientsTrouves.isEmpty()) {
                    client = clientsTrouves.get(0);
                }
                if (client != null) {
                    selectionnerClient(client);
                }
                evenement.consume();
            } else if (evenement.getCode() == KeyCode.ESCAPE) {
                fermerPopupClients();
                synchroniserChampClient();
                evenement.consume();
            }
        });

        contenuPopupClients.getChildren().setAll(listeClients);
        contenuPopupClients.getStyleClass().add("autocomplete-popup");
        URL css = VenteController.class.getResource(SceneUtil.BASE_CSS + "style.css");
        if (css != null) {
            contenuPopupClients.getStylesheets().add(css.toExternalForm());
        }
        popupClients.getContent().add(contenuPopupClients);
        popupClients.setAutoHide(true);
        popupClients.setAutoFix(true);
        popupClients.setHideOnEscape(true);

        delaiRechercheClient.setOnFinished(evenement -> executerRechercheClient());

        champRechercheClient.textProperty().addListener((obs, ancien, nouveau) -> {
            if (majChampClientAutomatique) return;
            delaiRechercheClient.playFromStart();
        });
        champRechercheClient.focusedProperty().addListener((obs, ancien, focus) -> {
            if (!focus) return;
            champRechercheClient.selectAll();
            Client client = clientCourant.get();
            boolean nomCourant = client != null
                    && nomComplet(client).trim().equals(champRechercheClient.getText());
            if (!nomCourant) {
                executerRechercheClient();
            }
        });
        champRechercheClient.addEventFilter(KeyEvent.KEY_PRESSED, evenement -> {
            switch (evenement.getCode()) {
                case DOWN -> {
                    if (!popupClients.isShowing()) {
                        delaiRechercheClient.stop();
                        executerRechercheClient();
                    }
                    deplacerSelectionClient(1);
                    evenement.consume();
                }
                case UP -> {
                    if (!popupClients.isShowing()) {
                        delaiRechercheClient.stop();
                        executerRechercheClient();
                    }
                    deplacerSelectionClient(-1);
                    evenement.consume();
                }
                case ENTER -> {
                    if (!popupClients.isShowing()) {
                        delaiRechercheClient.stop();
                        executerRechercheClient();
                    }
                    Client client = listeClients.getSelectionModel().getSelectedItem();
                    if (client == null && !clientsTrouves.isEmpty()) {
                        client = clientsTrouves.get(0);
                    }
                    if (client != null) {
                        selectionnerClient(client);
                    }
                    evenement.consume();
                }
                case ESCAPE -> {
                    if (popupClients.isShowing()) {
                        fermerPopupClients();
                        synchroniserChampClient();
                        evenement.consume();
                    }
                }
                default -> {
                }
            }
        });
    }

    private void executerRechercheClient() {
        try {
            List<Client> resultats = clientService.rechercherClients(champRechercheClient.getText());
            clientsTrouves.setAll(resultats.subList(0, Math.min(resultats.size(), MAX_RESULTATS_CLIENT)));
            listeClients.getSelectionModel().clearSelection();
            if (champRechercheClient.isFocused()) {
                afficherPopupClients();
            }
        } catch (DAOException e) {
            clientsTrouves.clear();
            fermerPopupClients();
            Log.erreur("Recherche de client impossible : " + e.getMessage());
        }
    }

    private void afficherPopupClients() {
        if (popupClients.isShowing()) {
            ajusterTaillePopupClients();
            return;
        }
        Bounds bornes = champRechercheClient.localToScreen(
                champRechercheClient.getBoundsInLocal());
        if (bornes == null) {
            return;
        }
        ajusterTaillePopupClients();
        popupClients.show(champRechercheClient, bornes.getMinX(), bornes.getMaxY() + 4);
    }

    private void ajusterTaillePopupClients() {
        contenuPopupClients.setPrefWidth(Math.max(420, champRechercheClient.getWidth()));
        int lignes = Math.max(1, Math.min(6, clientsTrouves.size()));
        listeClients.setPrefHeight(lignes * 56 + 2);
    }

    private void fermerPopupClients() {
        delaiRechercheClient.stop();
        popupClients.hide();
    }

    private void deplacerSelectionClient(int direction) {
        int taille = clientsTrouves.size();
        if (taille == 0) {
            return;
        }
        int index = listeClients.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            index = direction > 0 ? -1 : 0;
        }
        index = Math.floorMod(index + direction, taille);
        listeClients.getSelectionModel().select(index);
        listeClients.scrollTo(index);
    }

    private void synchroniserChampClient() {
        majChampClientAutomatique = true;
        try {
            Client client = clientCourant.get();
            champRechercheClient.setText(client == null ? "" : nomComplet(client).trim());
        } finally {
            majChampClientAutomatique = false;
        }
    }

    private void initialiserAutocompletion() {
        listeSuggestions.setItems(suggestions);
        listeSuggestions.setFixedCellSize(52);
        listeSuggestions.getStyleClass().add("autocomplete-list");
        listeSuggestions.setPlaceholder(new Label("Aucun médicament ne correspond à la recherche."));
        listeSuggestions.setCellFactory(colonne -> new ListCell<>() {
            private final Label nom = new Label();
            private final Label meta = new Label();
            private final Label badge = new Label();
            private final HBox contenu;

            {
                nom.getStyleClass().add("autocomplete-name");
                meta.getStyleClass().add("autocomplete-meta");
                badge.getStyleClass().add("badge");
                VBox textes = new VBox(2, nom, meta);
                HBox.setHgrow(textes, Priority.ALWAYS);
                contenu = new HBox(10, textes, badge);
                contenu.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(Medicament medicament, boolean vide) {
                super.updateItem(medicament, vide);
                if (vide || medicament == null) {
                    setText(null);
                    setGraphic(null);
                    setDisable(false);
                    return;
                }
                nom.setText(medicament.getNomMedicament());
                String categorie = medicament.getCategorieMedicament() == null
                        ? "Sans catégorie"
                        : medicament.getCategorieMedicament().getNomCategorie();
                int stock = stockDe(medicament);
                int disponible = quantiteAjoutable(medicament);
                String disponibilite;
                if (stock <= 0) {
                    disponibilite = "Rupture de stock";
                } else if (disponible <= 0) {
                    disponibilite = "Tout est déjà au panier";
                } else {
                    disponibilite = "Stock " + disponible;
                }
                meta.setText(String.format(Locale.FRENCH, "%s · %,.0f FCFA · %s",
                        categorie, medicament.getPrixDeVenteMedicament(), disponibilite));

                boolean ordonnance = "Ordonnance".equals(medicament.getTypeVente());
                badge.setText(ordonnance ? "Ordonnance" : "Vente libre");
                badge.getStyleClass().removeAll("badge-warning", "badge-success", "badge-danger");
                badge.getStyleClass().add(disponible <= 0
                        ? "badge-danger"
                        : (ordonnance ? "badge-warning" : "badge-success"));

                setText(null);
                setGraphic(contenu);
                setDisable(disponible <= 0);
            }
        });
        listeSuggestions.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> mettreAJourSelectionSuggestion(nouveau));
        listeSuggestions.setOnMouseClicked(evenement -> {
            if (evenement.getClickCount() == 2) {
                ajouterSuggestion();
            }
        });
        listeSuggestions.addEventFilter(KeyEvent.KEY_PRESSED, evenement -> {
            if (evenement.getCode() == KeyCode.ENTER) {
                ajouterSuggestion();
                evenement.consume();
            } else if (evenement.getCode() == KeyCode.ESCAPE) {
                fermerSuggestions();
                evenement.consume();
            }
        });

        configurerSpinnerQuantite(spinnerQuantiteSuggestion, 0);
        spinnerQuantiteSuggestion.setPrefWidth(86);
        spinnerQuantiteSuggestion.addEventFilter(KeyEvent.KEY_PRESSED, evenement -> {
            if (evenement.getCode() == KeyCode.ENTER) {
                ajouterSuggestion();
                evenement.consume();
            } else if (evenement.getCode() == KeyCode.ESCAPE) {
                fermerSuggestions();
                evenement.consume();
            }
        });

        labelDisponibiliteSuggestion.getStyleClass().add("hint-label");
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        boutonAjouterSuggestion.getStyleClass().addAll("btn-primary", "btn-small");
        boutonAjouterSuggestion.setDisable(true);
        boutonAjouterSuggestion.setOnAction(e -> ajouterSuggestion());
        HBox bas = new HBox(8, new Label("Quantité :"), spinnerQuantiteSuggestion,
                labelDisponibiliteSuggestion, espace, boutonAjouterSuggestion);
        bas.setAlignment(Pos.CENTER_LEFT);
        bas.getStyleClass().add("autocomplete-bottom");

        contenuPopupSuggestions.getChildren().setAll(listeSuggestions, bas);
        contenuPopupSuggestions.getStyleClass().add("autocomplete-popup");
        URL css = VenteController.class.getResource(SceneUtil.BASE_CSS + "style.css");
        if (css != null) {
            contenuPopupSuggestions.getStylesheets().add(css.toExternalForm());
        }
        popupSuggestions.getContent().add(contenuPopupSuggestions);
        popupSuggestions.setAutoHide(true);
        popupSuggestions.setAutoFix(true);
        popupSuggestions.setHideOnEscape(true);

        champRechercheMedicament.textProperty().addListener(
                (obs, ancien, nouveau) -> rafraichirSuggestions());
        champRechercheMedicament.focusedProperty().addListener((obs, ancien, focus) -> {
            if (focus) {
                rafraichirSuggestions();
                afficherSuggestions();
            }
        });
        champRechercheMedicament.addEventFilter(KeyEvent.KEY_PRESSED, evenement -> {
            switch (evenement.getCode()) {
                case DOWN -> {
                    afficherSuggestions();
                    deplacerSelectionSuggestion(1);
                    evenement.consume();
                }
                case UP -> {
                    afficherSuggestions();
                    deplacerSelectionSuggestion(-1);
                    evenement.consume();
                }
                case ENTER -> {
                    if (popupSuggestions.isShowing()) {
                        if (listeSuggestions.getSelectionModel().getSelectedItem() == null) {
                            selectionnerPremierDisponible();
                        } else {
                            ajouterSuggestion();
                        }
                        evenement.consume();
                    }
                }
                case ESCAPE -> {
                    if (popupSuggestions.isShowing()) {
                        fermerSuggestions();
                        evenement.consume();
                    }
                }
                default -> {
                }
            }
        });
    }

    private void initialiserCategories() {
        List<Categorie> choix = new ArrayList<>();
        choix.add(new Categorie(null, "Toutes les catégories"));
        try {
            choix.addAll(categorieService.trouverTous());
        } catch (DAOException e) {
            Log.erreur("Impossible de charger les catégories de vente : " + e.getMessage());
        }
        comboCategorie.setItems(FXCollections.observableArrayList(choix));
        comboCategorie.getSelectionModel().selectFirst();
        comboCategorie.valueProperty().addListener(
                (obs, ancien, nouveau) -> rafraichirSuggestions());
    }

    private void chargerDonneesVente() {
        try {
            catalogue.clear();
            catalogue.addAll(medicamentService.trouverTous());
            stockParMedicament.clear();
            for (Stock stock : stockService.trouverTous()) {
                if (stock.getMedicament() != null
                        && stock.getMedicament().getIdMedicament() != null) {
                    stockParMedicament.put(stock.getMedicament().getIdMedicament(),
                            stock.getQuantiteStockDisponible());
                }
            }
            chargerAjoutRapide();
            rafraichirSuggestions();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void chargerAjoutRapide() {
        medicamentsPopulaires.clear();
        try {
            for (Medicament medicament : medicamentService.trouverPlusVendus(AJOUT_RAPIDE_TAILLE * 3)) {
                if (peutEtrePropose(medicament)) {
                    medicamentsPopulaires.add(medicament);
                }
                if (medicamentsPopulaires.size() == AJOUT_RAPIDE_TAILLE) {
                    break;
                }
            }
        } catch (DAOException e) {
            Log.erreur("Impossible de charger les médicaments les plus vendus : " + e.getMessage());
        }
        if (medicamentsPopulaires.size() < AJOUT_RAPIDE_TAILLE) {
            catalogue.stream()
                    .filter(this::peutEtrePropose)
                    .filter(medicament -> medicamentsPopulaires.stream()
                            .noneMatch(populaire -> populaire.getIdMedicament()
                                    .equals(medicament.getIdMedicament())))
                    .sorted(Comparator.comparing(Medicament::getNomMedicament,
                            String.CASE_INSENSITIVE_ORDER))
                    .limit(AJOUT_RAPIDE_TAILLE - medicamentsPopulaires.size())
                    .forEach(medicamentsPopulaires::add);
        }
        rafraichirAjoutRapide();
    }

    private boolean peutEtrePropose(Medicament medicament) {
        return medicament != null
                && medicament.getIdMedicament() != null
                && !medicamentService.estExpire(medicament)
                && stockDe(medicament) > 0;
    }

    private void rafraichirAjoutRapide() {
        conteneurAjoutRapide.getChildren().clear();
        if (medicamentsPopulaires.isEmpty()) {
            Label vide = new Label("Aucun médicament disponible.");
            vide.getStyleClass().add("hint-label");
            conteneurAjoutRapide.getChildren().add(vide);
            return;
        }
        for (Medicament medicament : medicamentsPopulaires) {
            conteneurAjoutRapide.getChildren().add(creerCarteAjoutRapide(medicament));
        }
    }

    private Button creerCarteAjoutRapide(Medicament medicament) {
        Label nom = new Label(medicament.getNomMedicament());
        nom.getStyleClass().add("quick-add-name");
        nom.setMaxWidth(160);

        int stock = stockDe(medicament);
        int disponible = quantiteAjoutable(medicament);
        String statut;
        if (stock <= 0) {
            statut = "Rupture";
        } else if (disponible <= 0) {
            statut = "Tout au panier";
        } else {
            statut = disponible + " dispo";
        }
        Label meta = new Label(String.format(Locale.FRENCH, "%s · %,.0f FCFA",
                statut, medicament.getPrixDeVenteMedicament()));
        meta.getStyleClass().add("quick-add-meta");

        VBox textes = new VBox(2, nom, meta);
        textes.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(textes, Priority.ALWAYS);
        Label plus = new Label("+");
        plus.getStyleClass().add("quick-add-plus");
        HBox contenu = new HBox(8, textes, plus);
        contenu.setAlignment(Pos.CENTER_LEFT);

        Button carte = new Button();
        carte.setGraphic(contenu);
        carte.getStyleClass().add("quick-add-card");
        carte.setDisable(disponible <= 0);
        carte.setTooltip(new Tooltip("Choisir ce médicament et sa quantité"));
        carte.setOnAction(e -> choisirRapidement(medicament));
        return carte;
    }

    private void choisirRapidement(Medicament medicament) {
        comboCategorie.getSelectionModel().selectFirst();
        champRechercheMedicament.setText(medicament.getNomMedicament());
        rafraichirSuggestions();
        suggestions.stream()
                .filter(suggestion -> suggestion.getIdMedicament().equals(medicament.getIdMedicament()))
                .findFirst()
                .ifPresent(suggestion -> {
                    listeSuggestions.getSelectionModel().select(suggestion);
                    listeSuggestions.scrollTo(suggestion);
                });
        afficherSuggestions();
    }

    private void rafraichirSuggestions() {
        suggestions.setAll(filtrerMedicaments());
        listeSuggestions.getSelectionModel().clearSelection();
        if (champRechercheMedicament.isFocused()) {
            afficherSuggestions();
        }
    }

    private List<Medicament> filtrerMedicaments() {
        String recherche = normaliser(champRechercheMedicament.getText());
        Categorie categorie = comboCategorie.getValue();
        Integer idCategorie = categorie == null ? null : categorie.getIdCategorie();

        return catalogue.stream()
                .filter(medicament -> !medicamentService.estExpire(medicament))
                .filter(medicament -> idCategorie == null
                        || (medicament.getCategorieMedicament() != null
                        && idCategorie.equals(medicament.getCategorieMedicament().getIdCategorie())))
                .filter(medicament -> correspondARecherche(medicament, recherche))
                .sorted(Comparator
                        .comparing((Medicament medicament) ->
                                !normaliser(medicament.getNomMedicament()).startsWith(recherche))
                        .thenComparing(medicament -> normaliser(medicament.getNomMedicament())))
                .limit(MAX_SUGGESTIONS)
                .toList();
    }

    private boolean correspondARecherche(Medicament medicament, String recherche) {
        if (recherche.isBlank()) {
            return true;
        }
        if (normaliser(medicament.getNomMedicament()).contains(recherche)) {
            return true;
        }
        return medicament.getCategorieMedicament() != null
                && normaliser(medicament.getCategorieMedicament().getNomCategorie()).contains(recherche);
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        return Normalizer.normalize(valeur, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.FRENCH)
                .trim();
    }

    private void afficherSuggestions() {
        if (popupSuggestions.isShowing()) {
            ajusterTailleSuggestions();
            return;
        }
        Bounds bornes = champRechercheMedicament.localToScreen(
                champRechercheMedicament.getBoundsInLocal());
        if (bornes == null) {
            return;
        }
        ajusterTailleSuggestions();
        popupSuggestions.show(champRechercheMedicament, bornes.getMinX(), bornes.getMaxY() + 4);
    }

    private void ajusterTailleSuggestions() {
        contenuPopupSuggestions.setPrefWidth(Math.max(540, champRechercheMedicament.getWidth()));
        int lignes = Math.max(1, Math.min(6, suggestions.size()));
        listeSuggestions.setPrefHeight(lignes * 52 + 2);
    }

    private void fermerSuggestions() {
        popupSuggestions.hide();
    }

    private void deplacerSelectionSuggestion(int direction) {
        int taille = suggestions.size();
        if (taille == 0) {
            return;
        }
        int index = listeSuggestions.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            index = direction > 0 ? -1 : 0;
        }
        for (int i = 0; i < taille; i++) {
            index = Math.floorMod(index + direction, taille);
            Medicament medicament = suggestions.get(index);
            if (quantiteAjoutable(medicament) > 0) {
                listeSuggestions.getSelectionModel().select(index);
                listeSuggestions.scrollTo(index);
                return;
            }
        }
    }

    private void selectionnerPremierDisponible() {
        for (int i = 0; i < suggestions.size(); i++) {
            if (quantiteAjoutable(suggestions.get(i)) > 0) {
                listeSuggestions.getSelectionModel().select(i);
                listeSuggestions.scrollTo(i);
                return;
            }
        }
    }

    private void mettreAJourSelectionSuggestion(Medicament medicament) {
        int disponible = medicament == null ? 0 : quantiteAjoutable(medicament);
        configurerSpinnerQuantite(spinnerQuantiteSuggestion, disponible);
        if (medicament == null) {
            labelDisponibiliteSuggestion.setText("Sélectionnez un médicament");
        } else if (disponible <= 0) {
            labelDisponibiliteSuggestion.setText("Stock déjà utilisé dans le panier");
        } else {
            labelDisponibiliteSuggestion.setText(disponible
                    + (disponible == 1 ? " unité disponible" : " unités disponibles"));
        }
        boutonAjouterSuggestion.setDisable(disponible <= 0);
        boutonAjouter.setDisable(disponible <= 0);
    }

    private void configurerSpinnerQuantite(Spinner<Integer> spinner, int maximum) {
        SpinnerValueFactory.IntegerSpinnerValueFactory valeurs =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, Math.max(1, maximum), 1);
        valeurs.setWrapAround(false);
        spinner.setValueFactory(valeurs);
        spinner.setEditable(maximum > 0);
        spinner.setDisable(maximum <= 0);
    }

    private int quantiteSpinner(Spinner<Integer> spinner) {
        try {
            spinner.commitValue();
        } catch (RuntimeException ignored) {
        }
        Integer valeur = spinner.getValue();
        return valeur == null || valeur < 1 ? 1 : valeur;
    }

    private void ajouterSuggestion() {
        Medicament medicament = listeSuggestions.getSelectionModel().getSelectedItem();
        if (medicament == null) {
            return;
        }
        int maximum = quantiteAjoutable(medicament);
        if (maximum <= 0) {
            return;
        }
        int quantite = Math.min(quantiteSpinner(spinnerQuantiteSuggestion), maximum);
        if (ajouterMedicament(medicament, quantite)) {
            champRechercheMedicament.clear();
            fermerSuggestions();
        }
    }

    private int stockDe(Medicament medicament) {
        if (medicament == null || medicament.getIdMedicament() == null) {
            return 0;
        }
        return stockParMedicament.getOrDefault(medicament.getIdMedicament(), 0);
    }

    private int quantiteAuPanier(Integer idMedicament) {
        return panier.stream()
                .filter(ligne -> ligne.getMedicament().getIdMedicament().equals(idMedicament))
                .mapToInt(LignePanier::getQuantite)
                .sum();
    }

    private int quantiteAjoutable(Medicament medicament) {
        if (medicament == null || medicament.getIdMedicament() == null) {
            return 0;
        }
        return Math.max(0, stockDe(medicament) - quantiteAuPanier(medicament.getIdMedicament()));
    }

    private int quantiteMaxPourLigne(LignePanier ligne) {
        int quantiteAutresLignes = panier.stream()
                .filter(autre -> autre != ligne
                        && autre.getMedicament().getIdMedicament()
                        .equals(ligne.getMedicament().getIdMedicament()))
                .mapToInt(LignePanier::getQuantite)
                .sum();
        return Math.max(0, ligne.getStockDisponible() - quantiteAutresLignes);
    }

    private boolean ajouterMedicament(Medicament medicament, int quantite) {
        if (medicament == null || quantite <= 0) {
            return false;
        }
        int stock = stockDe(medicament);
        if (stock <= 0) {
            AlertUtil.avertissement("Ce médicament est en rupture de stock.");
            return false;
        }
        int ajoutable = quantiteAjoutable(medicament);
        if (ajoutable <= 0) {
            AlertUtil.avertissement("Tout le stock disponible de \""
                    + medicament.getNomMedicament() + "\" est déjà dans le panier.");
            return false;
        }
        if (quantite > ajoutable) {
            quantite = ajoutable;
            AlertUtil.avertissement("Quantité ajustée à " + quantite
                    + " unité(s) : stock disponible insuffisant.");
        }

        for (LignePanier ligne : panier) {
            if (ligne.getSource() == null
                    && ligne.getMedicament().getIdMedicament().equals(medicament.getIdMedicament())) {
                ligne.setQuantite(ligne.getQuantite() + quantite);
                recalculerTotal();
                rafraichirAjoutRapide();
                return true;
            }
        }
        panier.add(new LignePanier(medicament, stock, quantite, null));
        recalculerTotal();
        rafraichirAjoutRapide();
        return true;
    }


    private void configurerFile() {
        comboFiltre.setItems(FXCollections.observableArrayList(FILTRE_TOUTES, FILTRE_A_CONFIRMER, FILTRE_A_VENDRE));
        comboFiltre.setValue(FILTRE_TOUTES);
        comboFiltre.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltre());
        appliquerFiltre();

        colFileClient.setCellValueFactory(d -> new SimpleStringProperty(nomComplet(d.getValue().getClient())));
        colFileEnAttente.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getEnAttente()));
        colFileConfirmees.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getConfirmees()));
        colFileDepuis.setCellValueFactory(d -> new SimpleStringProperty(formaterDate(d.getValue().getPlusAncienne())));
        colFileDelai.setCellValueFactory(d -> new SimpleStringProperty(
                DelaiReservation.libelleDepuis(d.getValue().getPlusAncienne())));
        colFileDelai.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String delai, boolean vide) {
                super.updateItem(delai, vide);
                if (vide || delai == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(delai);
                    ResumeDemandesClient resume = getTableRow() == null ? null : getTableRow().getItem();
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + (resume == null ? "#6b7280"
                                    : DelaiReservation.couleurDepuis(resume.getPlusAncienne()))
                            + ";");
                }
            }
        });

        tableFile.setItems(fileFiltree);
        tableFile.setPlaceholder(new Label("Aucune demande à traiter."));
        tableFile.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> boutonTraiter.setDisable(nouveau == null));
        tableFile.setOnMouseClicked(e -> { if (e.getClickCount() == 2) traiterSelection(); });
    }

    private void appliquerFiltre() {
        String filtre = comboFiltre.getValue();
        fileFiltree.setPredicate(resume -> {
            if (FILTRE_A_CONFIRMER.equals(filtre)) return resume.getEnAttente() > 0;
            if (FILTRE_A_VENDRE.equals(filtre)) return resume.getConfirmees() > 0;
            return true;
        });
    }

    @FXML
    private void traiterSelection() {
        ResumeDemandesClient selection = tableFile.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        Integer idCible = selection.getClient().getIdClient();
        Client actuel = clientCourant.get();

        // Déjà sur ce client : on recharge simplement ses demandes.
        if (actuel != null && actuel.getIdClient().equals(idCible)) {
            rechargerDemandes();
            return;
        }
        selectionnerClient(selection.getClient());
    }

    private void selectionnerClient(Client client) {
        selectionnerClient(client, false);
    }

    private void selectionnerClient(Client client, boolean conserverPanier) {
        if (client == null) return;
        delaiRechercheClient.stop();

        Client actuel = clientCourant.get();
        if (actuel != null && Objects.equals(actuel.getIdClient(), client.getIdClient())) {
            fermerPopupClients();
            synchroniserChampClient();
            return;
        }
        if (!conserverPanier && !panier.isEmpty() && !confirmerAbandon()) {
            fermerPopupClients();
            synchroniserChampClient();
            return;
        }

        fermerPopupClients();
        conserverPanierAuChangementClient = conserverPanier;
        try {
            clientCourant.set(client);
        } finally {
            conserverPanierAuChangementClient = false;
        }
    }

    @FXML
    private void ajouterClient() {
        fermerPopupClients();
        boolean lignesReservation = panier.stream().anyMatch(l -> l.getSource() != null);
        if (lignesReservation
                && !AlertUtil.confirmer("Une vente est en cours. L'abandonner pour créer un nouveau client ?")) {
            return;
        }
        boolean conserverPanier = !lignesReservation;

        try {
            String cheminFxml = SceneUtil.BASE_FXML + "client_rapide.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();
            ClientRapideController formulaire = loader.getController();

            Stage fenetre = SceneUtil.fenetreModale(root, cheminFxml, "Nouveau client",
                    champRechercheClient.getScene().getWindow(), 520, 420);
            fenetre.showAndWait();

            Client client = formulaire.getClient();
            if (client == null) return;

            if (!conserverPanier) {
                panier.clear();
                recalculerTotal();
                rafraichirAjoutRapide();
            }
            selectionnerClient(client, conserverPanier);

            if (formulaire.estExistant()) {
                AlertUtil.info("Ce numéro correspond déjà à " + nomComplet(client)
                        + ". Le client a été sélectionné.");
            } else {
                AlertUtil.succes("Client ajouté : " + nomComplet(client) + ".");
            }
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir le formulaire client : " + e.getMessage());
        }
    }

    private boolean confirmerAbandon() {
        return AlertUtil.confirmer("Une vente est en cours. L'abandonner pour traiter un autre client ?");
    }


    private void configurerTableDemandes() {
        colDemandeNumero.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroReservation()));
        colDemandeMedicament.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicament().getNomMedicament()));
        colDemandeType.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getMedicament().getTypeVente())));
        colDemandeQuantite.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantite()));
        colDemandeDate.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getDateReservation())));
        colDemandeDelai.setCellValueFactory(d -> new SimpleStringProperty(
                DelaiReservation.libelle(d.getValue())));
        colDemandeDelai.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String delai, boolean vide) {
                super.updateItem(delai, vide);
                if (vide || delai == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(delai);
                    Reservation reservation = getTableRow() == null ? null : getTableRow().getItem();
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + (reservation == null ? "#6b7280" : DelaiReservation.couleur(reservation))
                            + ";");
                }
            }
        });

        tableDemandes.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> {
            boolean aucuneSelection = nouveau == null;
            boutonVoirOrdonnance.setDisable(aucuneSelection || nouveau.getIdOrdonnance() == null);
            boutonConfirmer.setDisable(aucuneSelection);
            boutonRefuser.setDisable(aucuneSelection);
        });
    }

    private void changerDeClient() {
        if (!conserverPanierAuChangementClient) {
            panier.clear();
        }
        conserverPanierAuChangementClient = false;
        demandesEnAttente.clear();
        demandesConfirmeesChargees.clear();
        recalculerTotal();
        rafraichirAjoutRapide();
        synchroniserChampClient();

        Client client = clientCourant.get();
        labelClientCourant.setText(client == null
                ? "Aucun client sélectionné"
                : "Vente pour : " + nomComplet(client).trim());
        if (client != null) {
            rechargerDemandes();
        }
    }

    private void rechargerDemandes() {
        rechargerDemandes(false);
    }

    private void rechargerDemandes(boolean silencieux) {
        Client client = clientCourant.get();
        if (client == null) return;

        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        Integer idSelection = selection == null ? null : selection.getIdReservation();

        try {
            demandesEnAttente.setAll(reservationService.trouverEnAttente(client));
            List<Reservation> confirmees = reservationService.trouverConfirmees(client);
            Set<Integer> idsConfirmees = new HashSet<>();
            for (Reservation confirmee : confirmees) {
                idsConfirmees.add(confirmee.getIdReservation());
            }
            demandesConfirmeesChargees.removeIf(d -> !idsConfirmees.contains(d.getIdReservation()));
            panier.removeIf(l -> l.getSource() != null
                    && !idsConfirmees.contains(l.getSource().getIdReservation()));

            Map<Integer, Paiement> paiementsParLot = new HashMap<>();
            for (Reservation confirmee : confirmees) {
                boolean dejaCharge = demandesConfirmeesChargees.stream()
                        .anyMatch(d -> d.getIdReservation().equals(confirmee.getIdReservation()));
                if (!dejaCharge) {
                    demandesConfirmeesChargees.add(confirmee);
                    Stock stock = stockService.trouverParMedicament(confirmee.getMedicament().getIdMedicament());
                    int disponible = stock != null ? stock.getQuantiteStockDisponible() : 0;
                    LignePanier ligne = new LignePanier(confirmee.getMedicament(), disponible,
                            confirmee.getQuantite(), confirmee);
                    ligne.setPaiement(paiementPourLot(paiementsParLot, confirmee.getIdLot()));
                    panier.add(ligne);
                }
            }
            for (LignePanier ligne : panier) {
                if (ligne.getSource() != null) {
                    ligne.setPaiement(paiementPourLot(paiementsParLot, ligne.getSource().getIdLot()));
                }
            }
            tablePanier.refresh();
            if (idSelection != null) {
                demandesEnAttente.stream()
                        .filter(demande -> idSelection.equals(demande.getIdReservation()))
                        .findFirst()
                        .ifPresent(demande -> tableDemandes.getSelectionModel().select(demande));
            }
            recalculerTotal();
            rafraichirAjoutRapide();
        } catch (DAOException e) {
            if (!silencieux) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }

    private Paiement paiementPourLot(Map<Integer, Paiement> cache, Integer idLot) {
        if (!cache.containsKey(idLot)) {
            cache.put(idLot, paiementService.trouverPourLotPharmacie(idLot));
        }
        return cache.get(idLot);
    }

    private void rafraichirDelais() {
        tableFile.refresh();
        if (clientCourant.get() == null) return;
        rechargerDemandes(true);
    }

    @FXML
    private void confirmerDemande() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        boolean ordonnanceVerifiee = false;
        if ("Ordonnance".equals(selection.getMedicament().getTypeVente())) {
            if (selection.getIdOrdonnance() != null) {
                try {
                    Ordonnance ordonnance = ordonnanceService.trouverParId(selection.getIdOrdonnance());
                    if (!Ordonnance.STATUT_VALIDEE.equals(ordonnance.getStatut())) {
                        AlertUtil.avertissement("Consultez et validez l'ordonnance avec le bouton "
                                + "« Voir l'ordonnance » avant de confirmer cette demande.");
                        return;
                    }
                } catch (DAOException e) {
                    AlertUtil.erreur(e.getMessage());
                    return;
                }
            } else if (!AlertUtil.confirmer("\"" + selection.getMedicament().getNomMedicament()
                    + "\" nécessite une ordonnance.\nAvez-vous vérifié l'ordonnance du client ?")) {
                return;
            } else {
                ordonnanceVerifiee = true;
            }
        }

        try {
            reservationService.confirmer(selection.getIdReservation(), ordonnanceVerifiee);
            rechargerDemandes();
            SuiviDemandes.rafraichir();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void voirOrdonnance() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null || selection.getIdOrdonnance() == null) return;

        try {
            Ordonnance ordonnance = ordonnanceService.trouverParId(selection.getIdOrdonnance());
            Path fichier = ordonnanceService.creerFichierTemporaire(ordonnance);
            FichierUtil.ouvrir(fichier);

            if (Ordonnance.STATUT_EN_ATTENTE.equals(ordonnance.getStatut())) {
                if (AlertUtil.confirmer("L'ordonnance de " + ordonnance.getNomOriginal()
                        + " est-elle valide ?\nOui : la valider pour confirmer les demandes concernées.")) {
                    ordonnanceService.valider(ordonnance.getIdOrdonnance());
                    AlertUtil.succes("Ordonnance validée.");
                } else if (AlertUtil.confirmer("Marquer cette ordonnance comme refusée ?\n"
                        + "Les demandes concernées ne pourront plus être confirmées.")) {
                    ordonnanceService.refuser(ordonnance.getIdOrdonnance());
                    AlertUtil.avertissement("Ordonnance refusée. Refusez maintenant les demandes concernées.");
                }
            }
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (Exception e) {
            AlertUtil.erreur("Impossible d'ouvrir l'ordonnance : " + e.getMessage());
        }
    }

    @FXML
    private void refuserDemande() {
        Reservation selection = tableDemandes.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        if (!AlertUtil.confirmer("Refuser la demande de \""
                + selection.getMedicament().getNomMedicament() + "\" ?")) {
            return;
        }

        try {
            reservationService.refuser(selection.getIdReservation());
            rechargerDemandes();
            SuiviDemandes.rafraichir();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }


    private void configurerColonnesPanier() {
        colMedicament.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicament().getNomMedicament()));
        colOrigine.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSource() != null ? "Demande" : "Comptoir"));
        colPaiement.setCellValueFactory(d -> new SimpleStringProperty(libellePaiement(d.getValue())));
        colPaiement.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean vide) {
                super.updateItem(item, vide);
                if (vide || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                    return;
                }
                LignePanier ligne = getTableView().getItems().get(getIndex());
                if (ligne.getSource() == null) {
                    setText("Comptoir");
                    setGraphic(null);
                    setStyle("-fx-text-fill: #6b7280;");
                    return;
                }
                Paiement paiement = ligne.getPaiement();
                if (paiement != null && paiement.estConfirme()) {
                    setText(paiement.getLibelleMoyen() + " · Payé");
                    setGraphic(null);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #16a34a;");
                    return;
                }
                setText(null);
                Label statut = new Label(paiement == null
                        ? "À encaisser" : paiement.getLibelleStatut());
                statut.setStyle("-fx-font-weight: bold; -fx-text-fill: #d97706;");
                if (!AccessControl.possede(SessionManager.getUtilisateurConnecte(),
                        Permission.ENCAISSER_PAIEMENT)) {
                    setGraphic(statut);
                    return;
                }
                Button bouton = new Button("Encaisser");
                bouton.getStyleClass().addAll("btn-secondary", "btn-small");
                bouton.setOnAction(e -> encaisser(ligne));
                HBox contenu = new HBox(6, statut, bouton);
                contenu.setAlignment(Pos.CENTER);
                setGraphic(contenu);
            }
        });

        colStockDisponible.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStockDisponible()));
        colPrixUnitaire.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrixUnitaire()));
        colSousTotal.setCellValueFactory(d -> d.getValue().sousTotalProperty());

        colQuantite.setCellValueFactory(d -> d.getValue().quantiteProperty().asObject());
        colQuantite.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));
        colQuantite.setOnEditCommit(evenement -> {
            LignePanier ligne = evenement.getRowValue();
            Integer nouvelleQuantite = evenement.getNewValue();

            if (nouvelleQuantite == null || nouvelleQuantite <= 0) {
                AlertUtil.avertissement("La quantité doit être supérieure à 0. Pour retirer la ligne, utilisez la corbeille.");
                tablePanier.refresh();
                return;
            }
            if (ligne.getSource() != null) {
                AlertUtil.avertissement("La quantité d'une demande confirmée ne peut pas être modifiée.");
                tablePanier.refresh();
                return;
            }
            int maximum = quantiteMaxPourLigne(ligne);
            if (nouvelleQuantite > maximum) {
                AlertUtil.avertissement("Quantité maximale pour cette ligne : " + maximum + ".");
                tablePanier.refresh();
                return;
            }
            ligne.setQuantite(nouvelleQuantite);
            recalculerTotal();
            rafraichirAjoutRapide();
        });

        colOrdonnance.setCellFactory(colonne -> new TableCell<>() {
            private final CheckBox caseVerification = new CheckBox();
            {
                caseVerification.setOnAction(e -> {
                    LignePanier ligne = getTableView().getItems().get(getIndex());
                    ligne.setOrdonnanceVerifiee(caseVerification.isSelected());
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getIndex() < 0 || getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    return;
                }
                LignePanier ligne = getTableView().getItems().get(getIndex());
                boolean surOrdonnance = "Ordonnance".equals(ligne.getMedicament().getTypeVente());
                caseVerification.setSelected(ligne.isOrdonnanceVerifiee());
                caseVerification.setDisable(ligne.getSource() != null);
                setGraphic(surOrdonnance ? caseVerification : null);
            }
        });

        colSupprimer.setCellFactory(colonne -> new TableCell<>() {
            private final Button bouton = new Button();
            {
                SVGPath icone = new SVGPath();
                icone.setContent("M4 7h16 M9 7V5h6v2 M7 7l1 13h8l1-13 M10 11v5 M14 11v5");
                icone.getStyleClass().add("button-glyph-danger");
                bouton.setGraphic(icone);
                bouton.setTooltip(new Tooltip("Retirer du panier"));
                bouton.getStyleClass().addAll("btn-danger", "btn-small");
                bouton.setOnAction(e -> retirerDuPanier(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : bouton);
            }
        });
    }

    private String libellePaiement(LignePanier ligne) {
        if (ligne.getSource() == null) return "Comptoir";
        Paiement paiement = ligne.getPaiement();
        if (paiement == null) return "À encaisser";
        return paiement.estConfirme() ? paiement.getLibelleMoyen() + " · Payé"
                : paiement.getLibelleStatut();
    }

    private void encaisser(LignePanier ligne) {
        if (ligne.getSource() == null) return;
        Paiement paiement = ligne.getPaiement();
        String message = paiement != null && paiement.estEnAttente()
                && !Paiement.MOYEN_CASH.equals(paiement.getMoyen())
                ? "Un paiement mobile est en attente pour cette commande.\n"
                + "Le remplacer par un encaissement en espèces ?"
                : "Confirmer l'encaissement en espèces de la commande "
                + ligne.getSource().getNumeroReservation() + " ?";
        if (!AlertUtil.confirmer(message)) return;
        try {
            paiementService.confirmerEspeces(ligne.getSource().getIdLot());
            AlertUtil.succes("Paiement en espèces confirmé.");
            rechargerDemandes();
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void retirerDuPanier(LignePanier ligne) {
        if (ligne.getSource() != null && ligne.getPaiement() != null
                && (ligne.getPaiement().estConfirme() || ligne.getPaiement().estEnAttente())) {
            AlertUtil.avertissement("Cette demande possède un paiement en cours ou confirmé : "
                    + "elle ne peut pas être retirée.");
            return;
        }
        if (ligne.getSource() != null
                && !AlertUtil.confirmer("Cette ligne vient d'une demande du client.\n"
                + "Si vous la retirez, la demande sera marquée « Refusée » à la validation de la vente.")) {
            return;
        }
        panier.remove(ligne);
        recalculerTotal();
        rafraichirAjoutRapide();
    }

    @FXML
    private void ajouterAuPanier() {
        if (listeSuggestions.getSelectionModel().getSelectedItem() == null) {
            afficherSuggestions();
            return;
        }
        ajouterSuggestion();
    }

    private void recalculerTotal() {
        double total = panier.stream().mapToDouble(LignePanier::getSousTotal).sum();
        labelTotal.setText(String.format("%.0f FCFA", total));
    }


    @FXML
    private void validerVente() {
        try {
            List<DetailVente> lignes = panier.stream().map(LignePanier::versDetailVente).toList();
            Vente vente = venteService.enregistrerVente(
                    clientCourant.get(), lignes, new ArrayList<>(demandesConfirmeesChargees));

            labelNumeroVente.setText("VT-" + Year.now().getValue() + "-" + String.format("%04d", vente.getIdVente()));
            AlertUtil.info("Vente enregistrée avec succès.");
            clientCourant.set(null);
            champRechercheMedicament.clear();
            fermerSuggestions();
            chargerDonneesVente();
            SuiviDemandes.rafraichir();
        } catch (DAOException e) {
            // Tout est annulé côté base : les demandes restent "Confirmée".
            AlertUtil.erreur(e.getMessage());
        }
    }


    private String nomComplet(Client client) {
        return client.getPrenom() + " " + client.getNom();
    }

    private String formaterDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat("dd/MM HH:mm").format(date);
    }


    public static class LignePanier {
        private final Medicament medicament;
        private final int stockDisponible;
        private final double prixUnitaire;
        private final Reservation source; // null = ligne ajoutée au comptoir
        private final SimpleIntegerProperty quantite;
        private final SimpleDoubleProperty sousTotal;
        private boolean ordonnanceVerifiee;
        private Paiement paiement;

        public LignePanier(Medicament medicament, int stockDisponible, int quantiteInitiale, Reservation source) {
            this.medicament = medicament;
            this.stockDisponible = stockDisponible;
            this.prixUnitaire = source != null
                    ? source.getPrixUnitaireEffectif()
                    : medicament.getPrixDeVenteMedicament();
            this.source = source;
            this.quantite = new SimpleIntegerProperty(quantiteInitiale);
            this.sousTotal = new SimpleDoubleProperty(quantiteInitiale * prixUnitaire);
            // Une demande confirmée a déjà eu son ordonnance vérifiée à la confirmation.
            this.ordonnanceVerifiee = source != null;
        }

        public Medicament getMedicament() { return medicament; }
        public int getStockDisponible() { return stockDisponible; }
        public double getPrixUnitaire() { return prixUnitaire; }
        public Reservation getSource() { return source; }

        public int getQuantiteMax() {
            return source == null ? stockDisponible : Math.min(stockDisponible, source.getQuantite());
        }

        public int getQuantite() { return quantite.get(); }
        public void setQuantite(int q) { quantite.set(q); sousTotal.set(q * prixUnitaire); }
        public SimpleIntegerProperty quantiteProperty() { return quantite; }

        public double getSousTotal() { return sousTotal.get(); }
        public SimpleDoubleProperty sousTotalProperty() { return sousTotal; }

        public boolean isOrdonnanceVerifiee() { return ordonnanceVerifiee; }
        public void setOrdonnanceVerifiee(boolean v) { this.ordonnanceVerifiee = v; }
        public Paiement getPaiement() { return paiement; }
        public void setPaiement(Paiement paiement) { this.paiement = paiement; }

        DetailVente versDetailVente() {
            DetailVente d = new DetailVente(medicament, quantite.get(), prixUnitaire);
            d.setOrdonnanceVerifiee(ordonnanceVerifiee);
            d.setReservationOrigine(source);
            return d;
        }
    }
}
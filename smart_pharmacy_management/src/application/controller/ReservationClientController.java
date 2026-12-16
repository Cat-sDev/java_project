package application.controller;

import application.exception.DAOException;
import application.model.FactureCommande;
import application.model.Ordonnance;
import application.model.Paiement;
import application.model.Reservation;
import application.model.ReservationGroupe;
import application.service.FactureCommandeService;
import application.service.OrdonnanceService;
import application.service.PaiementService;
import application.service.ReservationService;
import application.util.AlertUtil;
import application.util.DelaiReservation;
import application.util.FacturePdfUtil;
import application.util.FichierUtil;
import application.util.OrdonnanceDialog;
import application.util.PaiementDialog;
import application.util.PharmacyConfig;
import application.util.SceneUtil;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.function.Function;

public class ReservationClientController implements Initializable {

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";
    private static final long SEUIL_URGENCE_MS = 30L * 60L * 1000L;
    private static final PseudoClass URGENT = PseudoClass.getPseudoClass("urgent");

    @FXML private Label labelResume;
    @FXML private Label labelDetail;
    @FXML private Label labelDetailMontant;
    @FXML private TextField champRechercheReservations;
    @FXML private ToggleGroup groupeFiltres;
    @FXML private ToggleButton filtreTout;
    @FXML private TitledPane panneauOrdonnances;
    @FXML private TableView<ReservationGroupe> tableReservations;
    @FXML private TableColumn<ReservationGroupe, String> colNumero;
    @FXML private TableColumn<ReservationGroupe, Timestamp> colDateLot;
    @FXML private TableColumn<ReservationGroupe, Long> colDelai;
    @FXML private TableColumn<ReservationGroupe, Number> colNombreMedicaments;
    @FXML private TableColumn<ReservationGroupe, Double> colMontant;
    @FXML private TableColumn<ReservationGroupe, String> colValidation;
    @FXML private TableColumn<ReservationGroupe, String> colPaiement;
    @FXML private TableColumn<ReservationGroupe, Void> colActions;
    @FXML private TableView<Reservation> tableLignes;
    @FXML private TableColumn<Reservation, String> colMedicament;
    @FXML private TableColumn<Reservation, String> colType;
    @FXML private TableColumn<Reservation, Number> colQuantite;
    @FXML private TableColumn<Reservation, String> colStatut;

    @FXML private TableView<Ordonnance> tableOrdonnances;
    @FXML private TableColumn<Ordonnance, String> colOrdDate;
    @FXML private TableColumn<Ordonnance, String> colOrdFichier;
    @FXML private TableColumn<Ordonnance, String> colOrdStatut;
    @FXML private TableColumn<Ordonnance, Void> colOrdAction;

    private final ReservationService reservationService = new ReservationService();
    private final FactureCommandeService factureCommandeService = new FactureCommandeService();
    private final PaiementService paiementService = new PaiementService();
    private final OrdonnanceService ordonnanceService = new OrdonnanceService();
    private final ObservableList<ReservationGroupe> groupes = FXCollections.observableArrayList();
    private final FilteredList<ReservationGroupe> groupesFiltres =
            new FilteredList<>(groupes, groupe -> true);
    private final SortedList<ReservationGroupe> groupesTries = new SortedList<>(groupesFiltres);
    private final ObservableList<Reservation> lignes = FXCollections.observableArrayList();
    private final ObservableList<Ordonnance> ordonnances = FXCollections.observableArrayList();
    private final Map<Integer, Paiement> paiements = new HashMap<>();
    private final Set<Integer> lotsSansPaiement = new HashSet<>();
    private final Timeline rafraichissementAutomatique =
            new Timeline(new KeyFrame(Duration.seconds(30), e -> charger(true)));
    private final Timeline horlogeDelais =
            new Timeline(new KeyFrame(Duration.seconds(1), e -> rafraichirDelais()));

    private String filtreStatut = "TOUT";

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerTableReservations();
        configurerTableLignes();
        configurerTableOrdonnances();

        groupesTries.comparatorProperty().bind(tableReservations.comparatorProperty());
        tableReservations.setItems(groupesTries);
        tableLignes.setItems(lignes);
        tableOrdonnances.setItems(ordonnances);
        tableReservations.setPlaceholder(new Label("Vous n'avez encore fait aucune réservation."));
        tableLignes.setPlaceholder(new Label("Sélectionnez une réservation pour afficher ses médicaments."));
        tableOrdonnances.setPlaceholder(new Label("Vous n'avez encore envoyé aucune ordonnance."));

        champRechercheReservations.textProperty().addListener(
                (obs, ancien, nouveau) -> appliquerFiltre());
        tableReservations.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancienne, nouvelle) -> afficherLignes(nouvelle));
        groupeFiltres.selectedToggleProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau == null) {
                groupeFiltres.selectToggle(ancien);
                return;
            }
            filtreStatut = String.valueOf(nouveau.getUserData());
            appliquerFiltre();
        });
        filtreTout.setSelected(true);

        colDateLot.setSortType(TableColumn.SortType.DESCENDING);
        tableReservations.getSortOrder().setAll(colDateLot);

        rafraichissementAutomatique.setCycleCount(Timeline.INDEFINITE);
        horlogeDelais.setCycleCount(Timeline.INDEFINITE);
        tableReservations.sceneProperty().addListener((obs, ancienne, nouvelle) -> {
            if (nouvelle == null) {
                rafraichissementAutomatique.stop();
                horlogeDelais.stop();
            } else {
                rafraichissementAutomatique.play();
                horlogeDelais.play();
            }
        });
        charger(false);
    }

    @FXML
    private void actualiser() {
        charger(false);
    }

    @FXML
    private void telechargerFacture() {
        ReservationGroupe selection = tableReservations.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        try {
            FactureCommande facture = factureCommandeService.preparer(selection.getIdLot());

            FileChooser choix = new FileChooser();
            choix.setTitle("Télécharger la facture");
            choix.setInitialFileName(facture.getNumero() + ".pdf");
            choix.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Document PDF (*.pdf)", "*.pdf"));
            File fichier = choix.showSaveDialog(SceneUtil.stageDe(tableReservations));
            if (fichier == null) return;

            List<FacturePdfUtil.Ligne> lignesPdf = new ArrayList<>();
            for (FactureCommande.Ligne ligne : facture.getLignes()) {
                lignesPdf.add(new FacturePdfUtil.Ligne(
                        ligne.getMedicament(),
                        String.valueOf(ligne.getQuantite()),
                        formaterMontant(ligne.getPrixUnitaire()),
                        formaterMontant(ligne.getMontant())));
            }

            String telephone = PharmacyConfig.getTelephone();
            FacturePdfUtil.exporter(
                    fichier,
                    PharmacyConfig.getNom(),
                    PharmacyConfig.getAdresse(),
                    telephone.isBlank() ? "" : "Tél : " + telephone,
                    facture.getNumero(),
                    facture.getNumeroLot(),
                    formaterDateCourte(facture.getDate()),
                    facture.getClient(),
                    facture.getPharmacien(),
                    formaterMontant(facture.getMontantTotal()),
                    lignesPdf,
                    facture.getStatutPaiement(),
                    "Commande",
                    facture.getNoteLigne1(),
                    facture.getNoteLigne2());

            factureCommandeService.journaliserTelechargement(facture);
            AlertUtil.info("Facture téléchargée avec succès :\n" + fichier.getAbsolutePath());
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        } catch (IOException e) {
            AlertUtil.erreur("Impossible d'écrire le fichier PDF.\n\n" + e.getMessage());
        }
    }

    @FXML
    private void payerCommande() {
        ReservationGroupe selection = tableReservations.getSelectionModel().getSelectedItem();
        if (selection == null) return;
        try {
            Paiement paiement = paiementService.trouverPourLotClient(selection.getIdLot());
            if (paiement != null && paiement.estConfirme()) {
                AlertUtil.info("Cette commande est déjà payée.");
                return;
            }
            PaiementDialog.ouvrir(SceneUtil.stageDe(tableReservations), selection,
                    () -> charger(false));
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void configurerTableReservations() {
        colNumero.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getNumeroReservation()));
        colNumero.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String numero, boolean vide) {
                super.updateItem(numero, vide);
                setText(vide ? null : numero);
                setStyle(vide ? "" : "-fx-font-weight: bold; -fx-text-fill: #047857;");
            }
        });

        colDateLot.setComparator(Comparator.nullsLast(Comparator.<Timestamp>naturalOrder()));
        colDateLot.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getDateReservation()));
        colDateLot.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Timestamp date, boolean vide) {
                super.updateItem(date, vide);
                setText(vide ? null : formaterDate(date));
            }
        });

        colDelai.setComparator(Comparator.nullsLast(Comparator.<Long>naturalOrder()));
        colDelai.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                DelaiReservation.millisecondesRestantesActives(data.getValue().getLignes())));
        colDelai.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Long millisecondes, boolean vide) {
                super.updateItem(millisecondes, vide);
                if (vide || millisecondes == null) {
                    setText("—");
                    setStyle("");
                } else {
                    setText(DelaiReservation.formater(millisecondes));
                    ReservationGroupe groupe = getTableRow() == null ? null : getTableRow().getItem();
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + (groupe == null ? "#6b7280" : DelaiReservation.couleur(groupe.getLignes()))
                            + ";");
                }
            }
        });

        colNombreMedicaments.setCellValueFactory(data -> new SimpleIntegerProperty(
                data.getValue().getNombreMedicaments()));

        colMontant.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getMontantFacturable()));
        colMontant.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(Double montant, boolean vide) {
                super.updateItem(montant, vide);
                setText(vide || montant == null ? null : formaterMontant(montant));
            }
        });

        colValidation.setCellValueFactory(data -> new SimpleStringProperty(
                libelleValidation(data.getValue())));
        configurerColonneBadge(colValidation, this::classeValidation);

        colPaiement.setCellValueFactory(data -> new SimpleStringProperty(
                libellePaiement(data.getValue())));
        configurerColonneBadge(colPaiement, this::classePaiement);

        configurerColonneActions();

        tableReservations.setRowFactory(table -> new TableRow<>() {
            @Override
            protected void updateItem(ReservationGroupe groupe, boolean vide) {
                super.updateItem(groupe, vide);
                pseudoClassStateChanged(URGENT, !vide && groupe != null && estUrgent(groupe));
            }
        });
    }

    private void configurerColonneBadge(TableColumn<ReservationGroupe, String> colonne,
                                        Function<ReservationGroupe, String> classe) {
        colonne.setCellFactory(col -> new TableCell<>() {
            private final Label badge = new Label();

            {
                badge.getStyleClass().add("badge");
            }

            @Override
            protected void updateItem(String texte, boolean vide) {
                super.updateItem(texte, vide);
                if (vide || texte == null) {
                    setGraphic(null);
                    return;
                }
                ReservationGroupe groupe = getTableRow() == null ? null : getTableRow().getItem();
                badge.setText(texte);
                badge.getStyleClass().setAll("badge", classe.apply(groupe));
                setGraphic(badge);
            }
        });
    }

    private void configurerColonneActions() {
        colActions.setCellFactory(colonne -> new TableCell<>() {
            private final Button boutonPayer = new Button("Payer");
            private final Button boutonFacture = new Button("Facture");
            private final Button boutonDetails = new Button("Détails");
            private final HBox conteneur = new HBox(6, boutonPayer, boutonFacture, boutonDetails);

            {
                conteneur.getStyleClass().add("table-actions");
                boutonPayer.getStyleClass().addAll("btn-primary", "btn-small");
                boutonFacture.getStyleClass().addAll("btn-secondary", "btn-small");
                boutonDetails.getStyleClass().addAll("btn-secondary", "btn-small");

                boutonPayer.setOnAction(e -> selectionner(groupeCourant(), () -> payerCommande()));
                boutonFacture.setOnAction(e -> selectionner(groupeCourant(), () -> telechargerFacture()));
                boutonDetails.setOnAction(e -> ouvrirDetails(groupeCourant()));
            }

            private ReservationGroupe groupeCourant() {
                return getTableRow() == null ? null : getTableRow().getItem();
            }

            @Override
            protected void updateItem(Void item, boolean vide) {
                super.updateItem(item, vide);
                ReservationGroupe groupe = groupeCourant();
                if (vide || groupe == null) {
                    setGraphic(null);
                    return;
                }
                boutonPayer.setDisable(!peutPayer(groupe));
                boutonPayer.setTooltip(new Tooltip(raisonPaiement(groupe)));
                boutonFacture.setDisable(!groupe.estFacturable());
                boutonFacture.setTooltip(new Tooltip(groupe.estFacturable()
                        ? "Télécharger la facture de cette commande."
                        : "La facture sera disponible après traitement de toutes les lignes."));
                setGraphic(conteneur);
            }
        });
    }

    private void selectionner(ReservationGroupe groupe, Runnable action) {
        if (groupe == null) return;
        tableReservations.getSelectionModel().select(groupe);
        action.run();
    }

    private void ouvrirDetails(ReservationGroupe groupe) {
        if (groupe == null) return;
        tableReservations.getSelectionModel().select(groupe);
        tableReservations.scrollTo(groupe);
        tableLignes.requestFocus();
    }

    private void appliquerFiltre() {
        String filtre = champRechercheReservations.getText() == null
                ? "" : champRechercheReservations.getText().trim().toLowerCase();
        groupesFiltres.setPredicate(groupe -> correspondRecherche(groupe, filtre)
                && correspondStatut(groupe));
        if (!groupesFiltres.contains(tableReservations.getSelectionModel().getSelectedItem())) {
            tableReservations.getSelectionModel().clearSelection();
        }
    }

    private boolean correspondRecherche(ReservationGroupe groupe, String filtre) {
        return filtre.isEmpty()
                || contient(groupe.getNumeroReservation(), filtre)
                || contient(groupe.getResumeValidation(), filtre)
                || contient(formaterDate(groupe.getDateReservation()), filtre)
                || groupe.getLignes().stream().anyMatch(ligne -> ligne.getMedicament() != null
                && contient(ligne.getMedicament().getNomMedicament(), filtre));
    }

    private boolean correspondStatut(ReservationGroupe groupe) {
        return switch (filtreStatut) {
            case "EN_ATTENTE" -> groupe.compter(Reservation.STATUT_EN_ATTENTE) > 0;
            case "PRETES" -> estPrete(groupe);
            case "VENDUEES" -> groupe.aDesLignesVendues();
            case "NON_VALIDEES" -> estNonValidee(groupe);
            default -> true;
        };
    }

    private boolean estPrete(ReservationGroupe groupe) {
        return groupe.compter(Reservation.STATUT_EN_ATTENTE) == 0
                && !groupe.aDesLignesVendues()
                && !groupe.getLignesFacturables().isEmpty();
    }

    private boolean estNonValidee(ReservationGroupe groupe) {
        return groupe.compter(Reservation.STATUT_EN_ATTENTE) == 0
                && !groupe.aDesLignesVendues()
                && groupe.getLignesFacturables().isEmpty();
    }

    private boolean contient(String valeur, String filtre) {
        return valeur != null && valeur.toLowerCase().contains(filtre);
    }

    private void configurerTableLignes() {
        colMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament() != null
                        ? data.getValue().getMedicament().getNomMedicament() : ""));
        colType.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament() != null
                        && "Ordonnance".equals(data.getValue().getMedicament().getTypeVente())
                        ? "Ordonnance" : "Vente libre"));
        colQuantite.setCellValueFactory(data -> new SimpleIntegerProperty(
                data.getValue().getQuantite()));
        colStatut.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getStatut()));
        colStatut.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean vide) {
                super.updateItem(statut, vide);
                if (vide || statut == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(libelleStatut(statut));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + couleur(statut) + ";");
                }
            }
        });
    }

    private void configurerTableOrdonnances() {
        colOrdDate.setCellValueFactory(data -> new SimpleStringProperty(
                formaterDate(data.getValue().getDateUpload())));
        colOrdFichier.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getNomOriginal()));
        colOrdStatut.setCellValueFactory(data -> new SimpleStringProperty(
                libelleStatutOrdonnance(data.getValue().getStatut())));
        colOrdStatut.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean vide) {
                super.updateItem(statut, vide);
                if (vide || statut == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Ordonnance ordonnance = getTableRow() == null ? null : getTableRow().getItem();
                    setText(statut);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + couleurOrdonnance(ordonnance == null ? null : ordonnance.getStatut())
                            + ";");
                }
            }
        });
        colOrdAction.setCellFactory(colonne -> new TableCell<>() {
            private final Button bouton = new Button("Voir");
            {
                bouton.getStyleClass().addAll("btn-secondary", "btn-small");
                bouton.setOnAction(e -> {
                    if (getIndex() >= 0 && getIndex() < getTableView().getItems().size()) {
                        voirOrdonnance(getTableView().getItems().get(getIndex()));
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean vide) {
                super.updateItem(item, vide);
                setGraphic(vide ? null : bouton);
            }
        });
    }

    @FXML
    private void envoyerOrdonnance() {
        OrdonnanceDialog.envoyer(SceneUtil.stageDe(tableOrdonnances), () -> charger(false));
    }

    private void voirOrdonnance(Ordonnance ordonnance) {
        if (ordonnance == null) return;
        try {
            Ordonnance complete = ordonnanceService.trouverParId(ordonnance.getIdOrdonnance());
            Path fichier = ordonnanceService.creerFichierTemporaire(complete);
            FichierUtil.ouvrir(fichier);
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void charger(boolean silencieux) {
        try {
            ordonnances.setAll(ordonnanceService.trouverMesOrdonnances());
            panneauOrdonnances.setText("Mes ordonnances (" + ordonnances.size() + ")");
        } catch (DAOException e) {
            if (!silencieux) {
                AlertUtil.erreur(e.getMessage());
            }
        }

        Integer idSelection = tableReservations.getSelectionModel().getSelectedItem() == null
                ? null : tableReservations.getSelectionModel().getSelectedItem().getIdLot();
        try {
            List<Reservation> reservations = reservationService.trouverMesDemandes();
            List<ReservationGroupe> nouveaux = grouper(reservations);
            chargerPaiements(nouveaux);
            groupes.setAll(nouveaux);
            tableReservations.refresh();
            labelResume.setText(resume(reservations, nouveaux));

            if (nouveaux.isEmpty()) {
                lignes.clear();
                labelDetail.setText("Aucune réservation sélectionnée.");
                labelDetailMontant.setText("");
                return;
            }

            ReservationGroupe selection = idSelection == null ? null
                    : nouveaux.stream()
                            .filter(groupe -> idSelection.equals(groupe.getIdLot()))
                            .findFirst()
                            .orElse(null);
            if (selection == null || !tableReservations.getItems().contains(selection)) {
                ReservationGroupe premier = tableReservations.getItems().isEmpty()
                        ? null : tableReservations.getItems().get(0);
                if (premier != null) {
                    selection = premier;
                }
            }
            if (selection == null) {
                selection = nouveaux.get(0);
            }
            tableReservations.getSelectionModel().select(selection);
            afficherLignes(selection);
            rafraichirDelais();
        } catch (DAOException e) {
            if (!silencieux) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }

    private void chargerPaiements(List<ReservationGroupe> nouveaux) {
        paiements.clear();
        lotsSansPaiement.clear();
        for (ReservationGroupe groupe : nouveaux) {
            Integer idLot = groupe.getIdLot();
            if (idLot == null) continue;
            try {
                Paiement paiement = paiementService.trouverPourLotClient(idLot);
                if (paiement == null) {
                    lotsSansPaiement.add(idLot);
                } else {
                    paiements.put(idLot, paiement);
                }
            } catch (DAOException e) {
                // Statut de paiement indisponible : la colonne affiche « — ».
            }
        }
    }

    private boolean estPayee(ReservationGroupe groupe) {
        if (groupe.aDesLignesVendues()) return true;
        Paiement paiement = paiements.get(groupe.getIdLot());
        return paiement != null && paiement.estConfirme();
    }

    private boolean paiementInconnu(ReservationGroupe groupe) {
        Integer idLot = groupe.getIdLot();
        return idLot != null
                && !paiements.containsKey(idLot)
                && !lotsSansPaiement.contains(idLot);
    }

    private boolean peutPayer(ReservationGroupe groupe) {
        return groupe.estFacturable() && !estPayee(groupe) && !paiementInconnu(groupe);
    }

    private String raisonPaiement(ReservationGroupe groupe) {
        if (paiementInconnu(groupe)) {
            return "Le statut du paiement est indisponible pour le moment.";
        }
        if (groupe.aDesLignesVendues()) {
            return "Cette commande a déjà été retirée et réglée.";
        }
        if (estPayee(groupe)) {
            return "Cette commande est déjà payée.";
        }
        if (groupe.estFacturable()) {
            return "Payer cette commande par Wave, Orange Money ou espèces.";
        }
        if (groupe.compter(Reservation.STATUT_EN_ATTENTE) > 0) {
            return "Le paiement sera disponible après traitement de toutes les lignes.";
        }
        return "Aucune ligne validée à payer.";
    }

    private String libellePaiement(ReservationGroupe groupe) {
        if (groupe.aDesLignesVendues()) return "Réglée";
        Integer idLot = groupe.getIdLot();
        Paiement paiement = paiements.get(idLot);
        if (paiement == null) {
            return lotsSansPaiement.contains(idLot) ? "Non payée" : "—";
        }
        return switch (paiement.getStatut() == null ? "" : paiement.getStatut()) {
            case Paiement.STATUT_CONFIRME -> "Payée";
            case Paiement.STATUT_EN_ATTENTE -> "En attente";
            default -> paiement.getLibelleStatut();
        };
    }

    private String classePaiement(ReservationGroupe groupe) {
        if (groupe == null) return "badge-muted";
        if (groupe.aDesLignesVendues()) return "badge-success";
        Integer idLot = groupe.getIdLot();
        Paiement paiement = paiements.get(idLot);
        if (paiement == null) {
            return "badge-muted";
        }
        return switch (paiement.getStatut() == null ? "" : paiement.getStatut()) {
            case Paiement.STATUT_CONFIRME -> "badge-success";
            case Paiement.STATUT_EN_ATTENTE -> "badge-warning";
            case Paiement.STATUT_ECHOUE, Paiement.STATUT_EXPIRE -> "badge-danger";
            default -> "badge-muted";
        };
    }

    private String libelleValidation(ReservationGroupe groupe) {
        if (groupe.compter(Reservation.STATUT_EN_ATTENTE) > 0) return "En attente";
        if (groupe.aDesLignesVendues()) return "Vendue";
        if (!groupe.getLignesFacturables().isEmpty()) return "Validée";
        if (groupe.compter(Reservation.STATUT_ANNULEE) > 0) return "Annulée";
        return "Refusée";
    }

    private String classeValidation(ReservationGroupe groupe) {
        if (groupe == null) return "badge-muted";
        if (groupe.compter(Reservation.STATUT_EN_ATTENTE) > 0) return "badge-warning";
        if (groupe.aDesLignesVendues()) return "badge-info";
        if (!groupe.getLignesFacturables().isEmpty()) return "badge-success";
        if (groupe.compter(Reservation.STATUT_ANNULEE) > 0) return "badge-muted";
        return "badge-danger";
    }

    private List<ReservationGroupe> grouper(List<Reservation> reservations) {
        Map<Integer, List<Reservation>> parLot = new LinkedHashMap<>();
        for (Reservation reservation : reservations) {
            Integer cle = reservation.getIdLot() != null
                    ? reservation.getIdLot() : reservation.getIdReservation();
            if (cle == null) continue;
            parLot.computeIfAbsent(cle, ignored -> new ArrayList<>()).add(reservation);
        }

        List<ReservationGroupe> resultat = new ArrayList<>();
        for (Map.Entry<Integer, List<Reservation>> entree : parLot.entrySet()) {
            resultat.add(new ReservationGroupe(entree.getKey(), entree.getValue()));
        }
        return resultat;
    }

    private void afficherLignes(ReservationGroupe groupe) {
        if (groupe == null) {
            lignes.clear();
            labelDetail.setText("Sélectionnez une réservation pour afficher ses médicaments.");
            labelDetailMontant.setText("");
            return;
        }
        labelDetail.setText("Médicaments de la réservation " + groupe.getNumeroReservation());
        lignes.setAll(groupe.getLignes());
        labelDetailMontant.setText(groupe.getLignesFacturables().isEmpty()
                ? ""
                : "Total validé : " + formaterMontant(groupe.getMontantFacturable()));
    }

    private void rafraichirDelais() {
        tableReservations.refresh();
        for (Node noeud : tableReservations.lookupAll(".table-row-cell")) {
            if (noeud instanceof TableRow<?> ligne) {
                boolean urgent = ligne.getItem() instanceof ReservationGroupe groupe
                        && estUrgent(groupe);
                ligne.pseudoClassStateChanged(URGENT, urgent);
            }
        }
    }

    private boolean estUrgent(ReservationGroupe groupe) {
        Long millisecondes = DelaiReservation.millisecondesRestantesActives(groupe.getLignes());
        return millisecondes != null && millisecondes < SEUIL_URGENCE_MS;
    }

    private String resume(List<Reservation> reservations, List<ReservationGroupe> groupes) {
        if (reservations.isEmpty()) return "";
        long valides = reservations.stream()
                .filter(r -> Reservation.STATUT_CONFIRMEE.equals(r.getStatut())
                        || Reservation.STATUT_VENDUE.equals(r.getStatut()))
                .count();
        long nonValides = reservations.stream()
                .filter(r -> Reservation.STATUT_REFUSEE.equals(r.getStatut())
                        || Reservation.STATUT_ANNULEE.equals(r.getStatut()))
                .count();
        long attente = reservations.stream()
                .filter(r -> Reservation.STATUT_EN_ATTENTE.equals(r.getStatut()))
                .count();
        return groupes.size() + " réservation(s) · "
                + reservations.size() + " médicament(s) · "
                + valides + " validé(s) · "
                + nonValides + " non validé(s) · "
                + attente + " en attente";
    }

    private String formaterDate(Date date) {
        return date == null ? "—" : new SimpleDateFormat(FORMAT_DATE).format(date);
    }

    private String formaterDateCourte(Date date) {
        return date == null ? "-" : new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    private String formaterMontant(double montant) {
        return String.format(Locale.FRENCH, "%,.0f FCFA", montant);
    }

    private String libelleStatut(String statut) {
        return switch (statut) {
            case Reservation.STATUT_CONFIRMEE -> "Validé";
            case Reservation.STATUT_VENDUE -> "Vendu";
            case Reservation.STATUT_REFUSEE -> "Non validé";
            case Reservation.STATUT_ANNULEE -> "Annulé";
            default -> "En attente";
        };
    }

    private String libelleStatutOrdonnance(String statut) {
        return switch (statut) {
            case Ordonnance.STATUT_VALIDEE -> "Traitée";
            case Ordonnance.STATUT_REFUSEE -> "Refusée";
            case Ordonnance.STATUT_EN_ATTENTE -> "En attente de traitement";
            default -> statut == null ? "" : statut;
        };
    }

    private String couleurOrdonnance(String statut) {
        return switch (statut == null ? "" : statut) {
            case Ordonnance.STATUT_VALIDEE -> "#16a34a";
            case Ordonnance.STATUT_REFUSEE -> "#dc2626";
            default -> "#d97706";
        };
    }

    private String couleur(String statut) {
        return switch (statut) {
            case Reservation.STATUT_CONFIRMEE -> "#16a34a";
            case Reservation.STATUT_VENDUE -> "#2563eb";
            case Reservation.STATUT_REFUSEE -> "#dc2626";
            case Reservation.STATUT_ANNULEE -> "#6b7280";
            default -> "#d97706";
        };
    }
}

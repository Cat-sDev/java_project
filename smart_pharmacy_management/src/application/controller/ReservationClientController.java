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
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.Tooltip;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

public class ReservationClientController implements Initializable {

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";

    @FXML private Label labelResume;
    @FXML private Label labelDetail;
    @FXML private Button boutonPayer;
    @FXML private Button boutonFacture;
    @FXML private TableView<ReservationGroupe> tableReservations;
    @FXML private TableColumn<ReservationGroupe, String> colNumero;
    @FXML private TableColumn<ReservationGroupe, String> colDateLot;
    @FXML private TableColumn<ReservationGroupe, Number> colNombreMedicaments;
    @FXML private TableColumn<ReservationGroupe, String> colValidation;
    @FXML private TableColumn<ReservationGroupe, String> colDelai;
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
    private final ObservableList<Reservation> lignes = FXCollections.observableArrayList();
    private final ObservableList<Ordonnance> ordonnances = FXCollections.observableArrayList();
    private final Timeline rafraichissementAutomatique =
            new Timeline(new KeyFrame(Duration.seconds(30), e -> charger(true)));

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerTableReservations();
        configurerTableLignes();
        configurerTableOrdonnances();

        tableReservations.setItems(groupes);
        tableLignes.setItems(lignes);
        tableOrdonnances.setItems(ordonnances);
        tableReservations.setPlaceholder(new Label("Vous n'avez encore fait aucune réservation."));
        tableLignes.setPlaceholder(new Label("Sélectionnez une réservation pour afficher ses médicaments."));
        tableOrdonnances.setPlaceholder(new Label("Vous n'avez encore envoyé aucune ordonnance."));
        boutonPayer.setDisable(true);
        boutonPayer.setTooltip(new Tooltip("La commande doit être validée avant le paiement."));
        boutonFacture.setDisable(true);
        boutonFacture.setTooltip(new Tooltip("La facture sera disponible après validation de la commande."));

        tableReservations.getSelectionModel().selectedItemProperty()
                .addListener((obs, ancienne, nouvelle) -> afficherLignes(nouvelle));

        rafraichissementAutomatique.setCycleCount(Timeline.INDEFINITE);
        tableReservations.sceneProperty().addListener((obs, ancienne, nouvelle) -> {
            if (nouvelle == null) {
                rafraichissementAutomatique.stop();
            } else {
                rafraichissementAutomatique.play();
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
        colDateLot.setCellValueFactory(data -> new SimpleStringProperty(
                formaterDate(data.getValue().getDateReservation())));
        colNombreMedicaments.setCellValueFactory(data -> new SimpleIntegerProperty(
                data.getValue().getNombreMedicaments()));
        colValidation.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getResumeValidation()));
        colDelai.setCellValueFactory(data -> new SimpleStringProperty(
                DelaiReservation.libelle(data.getValue().getLignes())));
        colDelai.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String delai, boolean vide) {
                super.updateItem(delai, vide);
                if (vide || delai == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(delai);
                    ReservationGroupe groupe = getTableRow() == null ? null : getTableRow().getItem();
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + (groupe == null ? "#6b7280" : DelaiReservation.couleur(groupe.getLignes()))
                            + ";");
                }
            }
        });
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
            groupes.setAll(nouveaux);
            labelResume.setText(resume(reservations, nouveaux));

            if (nouveaux.isEmpty()) {
                lignes.clear();
                labelDetail.setText("Aucune réservation sélectionnée.");
                return;
            }

            ReservationGroupe selection = idSelection == null ? null
                    : nouveaux.stream()
                            .filter(groupe -> idSelection.equals(groupe.getIdLot()))
                            .findFirst()
                            .orElse(null);
            if (selection == null) {
                selection = nouveaux.get(0);
            }
            tableReservations.getSelectionModel().select(selection);
            afficherLignes(selection);
        } catch (DAOException e) {
            if (!silencieux) {
                AlertUtil.erreur(e.getMessage());
            }
        }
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
            boutonPayer.setDisable(true);
            boutonPayer.setTooltip(new Tooltip("Sélectionnez une commande validée."));
            boutonFacture.setDisable(true);
            boutonFacture.setTooltip(new Tooltip("Sélectionnez une commande validée."));
            return;
        }
        labelDetail.setText("Médicaments de la réservation " + groupe.getNumeroReservation());
        lignes.setAll(groupe.getLignes());

        boolean facturable = groupe.estFacturable();
        boolean vendue = groupe.aDesLignesVendues();
        boolean payee = vendue;
        boolean paiementVerifie = true;
        try {
            Paiement paiement = paiementService.trouverPourLotClient(groupe.getIdLot());
            payee = payee || (paiement != null && paiement.estConfirme());
        } catch (DAOException e) {
            paiementVerifie = false;
            boutonPayer.setTooltip(new Tooltip(e.getMessage()));
        }
        boutonPayer.setDisable(!facturable || payee || !paiementVerifie);
        if (paiementVerifie) {
            if (payee && vendue) {
                boutonPayer.setTooltip(new Tooltip("Cette commande a déjà été retirée et réglée."));
            } else if (payee) {
                boutonPayer.setTooltip(new Tooltip("Cette commande est déjà payée."));
            } else if (facturable) {
                boutonPayer.setTooltip(new Tooltip(
                        "Payer cette commande par Wave, Orange Money ou espèces."));
            } else if (groupe.compter(Reservation.STATUT_EN_ATTENTE) > 0) {
                boutonPayer.setTooltip(new Tooltip(
                        "Le paiement sera disponible après traitement de toutes les lignes."));
            } else {
                boutonPayer.setTooltip(new Tooltip("Aucune ligne validée à payer."));
            }
        }

        boutonFacture.setDisable(!facturable);
        if (facturable) {
            boutonFacture.setTooltip(new Tooltip(groupe.estPartielle()
                    ? "Télécharger la facture des lignes validées"
                    : "Télécharger la facture de cette commande"));
        } else if (groupe.compter(Reservation.STATUT_EN_ATTENTE) > 0) {
            boutonFacture.setTooltip(new Tooltip(
                    "La facture sera disponible après traitement de toutes les lignes."));
        } else {
            boutonFacture.setTooltip(new Tooltip("Aucune ligne validée à facturer."));
        }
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
        return date == null ? "-" : new SimpleDateFormat(FORMAT_DATE).format(date);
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

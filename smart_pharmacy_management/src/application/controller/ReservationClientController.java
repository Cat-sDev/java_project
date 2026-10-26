package application.controller;

import application.exception.DAOException;
import application.model.Reservation;
import application.model.ReservationGroupe;
import application.service.ReservationService;
import application.util.AlertUtil;
import application.util.DelaiReservation;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Duration;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class ReservationClientController implements Initializable {

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";

    @FXML private Label labelResume;
    @FXML private Label labelDetail;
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

    private final ReservationService reservationService = new ReservationService();
    private final ObservableList<ReservationGroupe> groupes = FXCollections.observableArrayList();
    private final ObservableList<Reservation> lignes = FXCollections.observableArrayList();
    private final Timeline rafraichissementAutomatique =
            new Timeline(new KeyFrame(Duration.seconds(30), e -> charger(true)));

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerTableReservations();
        configurerTableLignes();

        tableReservations.setItems(groupes);
        tableLignes.setItems(lignes);
        tableReservations.setPlaceholder(new Label("Vous n'avez encore fait aucune réservation."));
        tableLignes.setPlaceholder(new Label("Sélectionnez une réservation pour afficher ses médicaments."));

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

    private void charger(boolean silencieux) {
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
            return;
        }
        labelDetail.setText("Médicaments de la réservation " + groupe.getNumeroReservation());
        lignes.setAll(groupe.getLignes());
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

    private String libelleStatut(String statut) {
        return switch (statut) {
            case Reservation.STATUT_CONFIRMEE -> "Validé";
            case Reservation.STATUT_VENDUE -> "Vendu";
            case Reservation.STATUT_REFUSEE -> "Non validé";
            case Reservation.STATUT_ANNULEE -> "Annulé";
            default -> "En attente";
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

package application.controller;

import application.exception.DAOException;
import application.model.Reservation;
import application.service.ReservationService;
import application.util.AlertUtil;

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
import java.util.Date;
import java.util.ResourceBundle;

public class ReservationClientController implements Initializable {

    private static final String FORMAT_DATE = "dd/MM/yyyy HH:mm";

    @FXML private Label labelResume;
    @FXML private TableView<Reservation> tableReservations;
    @FXML private TableColumn<Reservation, String> colMedicament;
    @FXML private TableColumn<Reservation, Number> colQuantite;
    @FXML private TableColumn<Reservation, String> colDate;
    @FXML private TableColumn<Reservation, String> colStatut;

    private final ReservationService reservationService = new ReservationService();
    private final ObservableList<Reservation> reservations = FXCollections.observableArrayList();
    private final Timeline rafraichissementAutomatique =
            new Timeline(new KeyFrame(Duration.seconds(30), e -> charger(true)));

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colMedicament.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getMedicament() != null
                        ? data.getValue().getMedicament().getNomMedicament() : ""));
        colQuantite.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getQuantite()));
        colDate.setCellValueFactory(data -> new SimpleStringProperty(formaterDate(data.getValue().getDateReservation())));
        colStatut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatut()));

        colStatut.setCellFactory(col -> new TableCell<Reservation, String>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(statut);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + couleur(statut) + ";");
                }
            }
        });

        tableReservations.setItems(reservations);
        tableReservations.setPlaceholder(new Label("Vous n'avez encore fait aucune demande."));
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

    private void charger(boolean silencieux) {
        try {
            reservations.setAll(reservationService.trouverMesDemandes());
            labelResume.setText(resume());
        } catch (DAOException e) {
            if (!silencieux) {
                AlertUtil.erreur(e.getMessage());
            }
        }
    }

    private String resume() {
        if (reservations.isEmpty()) return "";
        return compter(Reservation.STATUT_EN_ATTENTE) + " en attente · "
                + compter(Reservation.STATUT_CONFIRMEE) + " confirmée(s) · "
                + compter(Reservation.STATUT_VENDUE) + " vendue(s) · "
                + compter(Reservation.STATUT_REFUSEE) + " refusée(s) · "
                + compter(Reservation.STATUT_ANNULEE) + " annulée(s)";
    }

    private long compter(String statut) {
        return reservations.stream().filter(r -> statut.equals(r.getStatut())).count();
    }

    private String formaterDate(Date date) {
        return date == null ? "-" : new SimpleDateFormat(FORMAT_DATE).format(date);
    }

    private String couleur(String statut) {
        return switch (statut) {
            case Reservation.STATUT_CONFIRMEE -> "#16a34a";
            case Reservation.STATUT_VENDUE -> "#2563eb";
            case Reservation.STATUT_REFUSEE -> "#dc2626";
            case Reservation.STATUT_ANNULEE -> "#6b7280";
            default -> "#d97706"; // En attente
        };
    }
}
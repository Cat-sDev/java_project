package application.controller;

import application.exception.DAOException;
import application.model.JournalEntree;
import application.service.JournalActiviteService;
import application.util.AlertUtil;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class JournalActiviteController implements Initializable {

    private static final DateTimeFormatter FORMAT_DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int LIMITE_JOURNAL = 200;

    @FXML private TableView<JournalEntree> tableJournal;
    @FXML private TableColumn<JournalEntree, String> colJournalDate;
    @FXML private TableColumn<JournalEntree, String> colJournalAction;
    @FXML private TableColumn<JournalEntree, String> colJournalUtilisateur;

    private final JournalActiviteService journalActiviteService = new JournalActiviteService();
    private final ObservableList<JournalEntree> donneesJournal = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnesJournal();
        chargerDonnees();
    }

    private void configurerColonnesJournal() {
        colJournalDate.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(
                data.getValue().getDateHeure() != null
                        ? data.getValue().getDateHeure().format(FORMAT_DATE_HEURE)
                        : "—"));
        colJournalAction.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getAction()));
        colJournalUtilisateur.setCellValueFactory(data -> new ReadOnlyObjectWrapper<>(data.getValue().getUtilisateur()));
        tableJournal.setItems(donneesJournal);
    }

    private void chargerDonnees() {
        try {
            donneesJournal.setAll(journalActiviteService.lister(LIMITE_JOURNAL));
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }
}

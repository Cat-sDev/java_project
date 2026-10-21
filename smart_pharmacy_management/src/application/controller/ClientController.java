package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.service.ClientService;
import application.util.AlertUtil;
import application.util.SceneUtil;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientController implements Initializable {

    @FXML private TextField champRecherche;
    @FXML private Button boutonHistorique;
    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colPrenom;
    @FXML private TableColumn<Client, String> colTelephone;
    @FXML private TableColumn<Client, String> colAdresse;
    @FXML private TableColumn<Client, String> colEmail;

    private final ClientService clientService = new ClientService();
    private final ObservableList<Client> donnees = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableClients.setItems(donnees);

        // Le bouton actif que si un client est sélectionné.
        tableClients.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancqien, nouveau) -> boutonHistorique.setDisable(nouveau == null));

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rechercher(nouveau));
        rechercher("");
    }

    private void rechercher(String motCle) {
        try {
            donnees.setAll(motCle == null || motCle.isBlank()
                    ? clientService.trouverTous()
                    : clientService.rechercherParNom(motCle));
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    @FXML
    private void ouvrirHistorique() {
        Client selection = tableClients.getSelectionModel().getSelectedItem();
        if (selection == null) return;

        try {
            String cheminFxml = SceneUtil.BASE_FXML + "historique_client.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();

            ClientHistoriqueController controleur = loader.getController();
            controleur.initialiser(selection);

            // Une fenêtre modale n'hérite pas des styles de la scène principale :
            // on lui applique le CSS de l'application (au nœud ET à la scène),
            // sans deviner de nom de fichier CSS.
            Stage fenetre = SceneUtil.fenetreModale(root, cheminFxml, "Historique d'achats",
                    tableClients.getScene().getWindow(), 900, 650);
            fenetre.showAndWait();
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de l'ouverture de l'historique : " + e.getMessage());
        }
    }
}
package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.service.ClientService;
import application.util.AlertUtil;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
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

    // Passe par le service : GERER_CLIENTS est donc vérifié à chaque lecture.
    private final ClientService clientService = new ClientService();
    private final ObservableList<Client> donnees = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Noms de propriétés = getters réels : getNom(), getPrenom(), getTelephone(),
        // getAdresse(), getEmail() (l'ancienne version utilisait "idCl"/"idUtil", inexistants).
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        tableClients.setItems(donnees);

        // Le bouton n'est actif que si un client est sélectionné.
        tableClients.getSelectionModel().selectedItemProperty().addListener(
                (obs, ancien, nouveau) -> boutonHistorique.setDisable(nouveau == null));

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
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/ressources/com/pharmacy/fxml/historique_client.fxml"));
            Parent root = loader.load();

            ClientHistoriqueController controleur = loader.getController();
            controleur.initialiser(selection);

            // Une fenêtre modale n'hérite pas des styles de la scène principale :
            // on recopie ceux de la fenêtre appelante, sans deviner de nom de fichier CSS.
            Scene scene = new Scene(root, 800, 600);
            scene.getStylesheets().addAll(tableClients.getScene().getStylesheets());

            Stage fenetre = new Stage();
            fenetre.initOwner(tableClients.getScene().getWindow());
            fenetre.initModality(Modality.APPLICATION_MODAL);
            fenetre.setTitle("Historique d'achats");
            fenetre.setScene(scene);
            fenetre.showAndWait();
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de l'ouverture de l'historique : " + e.getMessage());
        }
    }
}
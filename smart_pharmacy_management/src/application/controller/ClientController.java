package application.controller;

import application.exception.DAOException;
import application.model.Client;
import application.service.ClientService;
import application.util.AccessControl;
import application.util.AlertUtil;
import application.util.Permission;
import application.util.SceneUtil;
import application.util.SessionManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class ClientController implements Initializable {

    @FXML private TextField champRecherche;
    @FXML private TableView<Client> tableClients;
    @FXML private TableColumn<Client, String> colNom;
    @FXML private TableColumn<Client, String> colPrenom;
    @FXML private TableColumn<Client, String> colTelephone;
    @FXML private TableColumn<Client, String> colAdresse;
    @FXML private TableColumn<Client, String> colEmail;
    @FXML private TableColumn<Client, String> colStatut;
    @FXML private TableColumn<Client, Void> colActions;

    private final ClientService clientService = new ClientService();
    private final ObservableList<Client> donnees = FXCollections.observableArrayList();
    private final boolean administrateur = AccessControl.possede(
            SessionManager.getUtilisateurConnecte(), Permission.GERER_UTILISATEURS);
    private final boolean peutModifier = AccessControl.possede(
            SessionManager.getUtilisateurConnecte(), Permission.MODIFIER_CLIENT);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adresse"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colStatut.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().isSuspendu() ? "Suspendu" : "Actif"));
        colStatut.setCellFactory(colonne -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                if (empty || statut == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(statut);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: "
                            + ("Suspendu".equals(statut) ? "#dc2626" : "#16a34a") + ";");
                }
            }
        });
        configurerActions();

        tableClients.setItems(donnees);
        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> rechercher(nouveau));
        rechercher("");
    }

    private void configurerActions() {
        colActions.setCellFactory(colonne -> new TableCell<>() {
            private final Button btnModifier = new Button();
            private final Button btnSuspendre = new Button();
            private final Button btnActivite = new Button();
            private final SVGPath iconeSuspendre = new SVGPath();
            private final Tooltip infoSuspendre = new Tooltip();
            private final HBox conteneur = new HBox(6, btnModifier, btnSuspendre, btnActivite);
            {
                conteneur.getStyleClass().add("table-actions");

                SVGPath iconeModifier = new SVGPath();
                iconeModifier.setContent("M4 20h4L18 10l-4-4L4 16v4z M14 6l4 4");
                iconeModifier.getStyleClass().add("button-glyph-secondary");
                btnModifier.setGraphic(iconeModifier);
                btnModifier.setTooltip(new Tooltip("Modifier"));
                btnModifier.setAccessibleText("Modifier le client");
                btnModifier.getStyleClass().addAll("btn-secondary", "btn-small");

                iconeSuspendre.getStyleClass().add("button-glyph-secondary");
                btnSuspendre.setGraphic(iconeSuspendre);
                btnSuspendre.setTooltip(infoSuspendre);
                btnSuspendre.getStyleClass().addAll("btn-secondary", "btn-small");

                SVGPath iconeActivite = new SVGPath();
                iconeActivite.setContent("M6 3h12v18l-3-2-3 2-3-2-3 2V3Z M9 7h6 M9 11h6 M9 15h4");
                iconeActivite.getStyleClass().add("button-glyph-secondary");
                btnActivite.setGraphic(iconeActivite);
                btnActivite.setTooltip(new Tooltip("Voir l'activité"));
                btnActivite.setAccessibleText("Voir l'activité du client");
                btnActivite.getStyleClass().addAll("btn-secondary", "btn-small");

                btnModifier.setOnAction(e -> ouvrirModification(getTableView().getItems().get(getIndex())));
                btnSuspendre.setOnAction(e -> basculerSuspension(getTableView().getItems().get(getIndex())));
                btnActivite.setOnAction(e -> ouvrirActivite(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Client client = getTableView().getItems().get(getIndex());
                    boolean suspendu = client.isSuspendu();
                    iconeSuspendre.setContent(suspendu ? "M8 5l11 7-11 7z" : "M9 5v14 M15 5v14");
                    infoSuspendre.setText(suspendu ? "Réactiver" : "Suspendre");
                    btnSuspendre.setAccessibleText(suspendu ? "Réactiver le client" : "Suspendre le client");
                    btnModifier.setVisible(peutModifier);
                    btnModifier.setManaged(peutModifier);
                    btnSuspendre.setVisible(administrateur);
                    btnSuspendre.setManaged(administrateur);
                    setGraphic(conteneur);
                }
            }
        });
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

    private void ouvrirModification(Client client) {
        try {
            String cheminFxml = SceneUtil.BASE_FXML + "client_form.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();

            ClientFormController controleur = loader.getController();
            controleur.initialiser(client, () -> rechercher(champRecherche.getText()));

            Stage fenetre = SceneUtil.fenetreModale(root, cheminFxml, "Modifier le client",
                    tableClients.getScene().getWindow(), 700, 620);
            fenetre.showAndWait();
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de l'ouverture du formulaire : " + e.getMessage());
        }
    }

    private void basculerSuspension(Client client) {
        boolean suspendre = !client.isSuspendu();
        String action = suspendre ? "Suspendre" : "Réactiver";
        String consequence = suspendre
                ? "Le client ne pourra plus se connecter à l'application."
                : "Le client pourra de nouveau se connecter.";
        if (!AlertUtil.confirmer(action + " " + client.getPrenom() + " " + client.getNom()
                + " ?\n" + consequence)) {
            return;
        }
        try {
            clientService.modifierSuspensionClient(client.getIdClient(), suspendre);
            rechercher(champRecherche.getText());
        } catch (DAOException e) {
            AlertUtil.erreur(e.getMessage());
        }
    }

    private void ouvrirActivite(Client client) {
        try {
            String cheminFxml = SceneUtil.BASE_FXML + "historique_client.fxml";
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
            Parent root = loader.load();

            ClientHistoriqueController controleur = loader.getController();
            controleur.initialiser(client);

            Stage fenetre = SceneUtil.fenetreModale(root, cheminFxml, "Activité du client",
                    tableClients.getScene().getWindow(), 900, 700);
            fenetre.showAndWait();
        } catch (Exception e) {
            AlertUtil.erreur("Erreur lors de l'ouverture de l'activité : " + e.getMessage());
        }
    }
}

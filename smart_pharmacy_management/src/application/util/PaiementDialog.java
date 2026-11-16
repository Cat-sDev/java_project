package application.util;

import application.exception.DAOException;
import application.model.Paiement;
import application.model.ReservationGroupe;
import application.service.PaiementService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

public final class PaiementDialog {

    private static final String FEUILLE_DE_STYLE =
            SceneUtil.BASE_FXML + "reservation_client.fxml";

    private PaiementDialog() {}

    public static void ouvrir(Window proprietaire, ReservationGroupe groupe,
                              Runnable surSucces) {
        if (groupe == null) return;

        PaiementService paiementService = new PaiementService();
        Runnable succes = surSucces != null ? surSucces : () -> {};

        Stage fenetre = new Stage();
        if (proprietaire != null) {
            fenetre.initOwner(proprietaire);
        }
        fenetre.initModality(Modality.APPLICATION_MODAL);
        fenetre.setTitle("Payer ma commande");
        fenetre.setResizable(false);

        Label titre = new Label("Payer ma commande");
        titre.getStyleClass().add("form-title");

        Label sousTitre = new Label(groupe.getNumeroReservation() + " · "
                + formaterMontant(groupe.getMontantFacturable()));
        sousTitre.getStyleClass().add("form-subtitle");

        Label consigne = new Label("Choisissez votre moyen de paiement.");
        consigne.getStyleClass().add("field-label");

        ToggleGroup choix = new ToggleGroup();
        RadioButton wave = new RadioButton("Wave");
        wave.setToggleGroup(choix);
        wave.setUserData(Paiement.MOYEN_WAVE);
        RadioButton orange = new RadioButton("Orange Money");
        orange.setToggleGroup(choix);
        orange.setUserData(Paiement.MOYEN_ORANGE_MONEY);
        RadioButton cash = new RadioButton("Espèces au comptoir");
        cash.setToggleGroup(choix);
        cash.setUserData(Paiement.MOYEN_CASH);

        HBox methodes = new HBox(18,
                methode(wave, "Paiement mobile"),
                methode(orange, "Paiement mobile"),
                methode(cash, "À régler au pharmacien"));
        methodes.setAlignment(Pos.CENTER_LEFT);

        Button continuer = new Button("Continuer");
        continuer.getStyleClass().add("btn-primary");
        continuer.setDisable(true);
        choix.selectedToggleProperty().addListener((obs, ancien, nouveau) ->
                continuer.setDisable(nouveau == null));

        VBox details = new VBox(10);
        details.setVisible(false);
        details.setManaged(false);

        continuer.setOnAction(e -> {
            Toggle selection = choix.getSelectedToggle();
            if (selection == null) return;
            try {
                Paiement paiement = paiementService.initier(
                        groupe.getIdLot(), (String) selection.getUserData());
                afficherDetails(details, fenetre, paiement, paiementService, succes);
                methodes.setDisable(true);
                continuer.setDisable(true);
            } catch (DAOException ex) {
                AlertUtil.erreur(ex.getMessage());
            }
        });

        Button fermer = new Button("Fermer");
        fermer.getStyleClass().add("btn-secondary");
        fermer.setOnAction(e -> fenetre.close());

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox pied = new HBox(10, espace, fermer);
        pied.setAlignment(Pos.CENTER_RIGHT);

        VBox contenu = new VBox(14,
                titre, sousTitre,
                new Separator(),
                consigne, methodes, continuer,
                details);

        ScrollPane zone = new ScrollPane(contenu);
        zone.setFitToWidth(true);
        zone.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        zone.setPannable(true);
        zone.setMinHeight(0);
        zone.getStyleClass().add("main-scroll");
        VBox.setVgrow(zone, Priority.ALWAYS);

        VBox racine = new VBox(14, zone, new Separator(), pied);
        racine.setMinHeight(0);
        racine.setPadding(new Insets(22));
        racine.getStyleClass().add("root-app");

        Scene scene = new Scene(racine, 560, 420);
        SceneUtil.appliquerCss(racine, FEUILLE_DE_STYLE);
        SceneUtil.appliquerCss(scene, FEUILLE_DE_STYLE);

        fenetre.setScene(scene);
        fenetre.setHeight(hauteurFenetre(420));
        fenetre.centerOnScreen();
        fenetre.showAndWait();
    }

    private static VBox methode(RadioButton bouton, String aide) {
        Label libelle = new Label(aide);
        libelle.getStyleClass().add("hint-label");
        VBox bloc = new VBox(3, bouton, libelle);
        bloc.setMinWidth(150);
        return bloc;
    }

    private static void afficherDetails(VBox details, Stage fenetre, Paiement paiement,
                                        PaiementService paiementService, Runnable succes) {
        details.getChildren().clear();
        details.setVisible(true);
        details.setManaged(true);

        Label reference = new Label("Référence : " + paiement.getReference());
        reference.getStyleClass().add("hint-label");
        Label montant = new Label("Montant : " + formaterMontant(paiement.getMontant()));
        montant.getStyleClass().add("field-label");

        details.getChildren().addAll(reference, montant);

        if (Paiement.MOYEN_CASH.equals(paiement.getMoyen())) {
            Label information = new Label(
                    "Paiement en espèces en attente. Présentez la référence au pharmacien "
                            + "pour confirmer l'encaissement.");
            information.setWrapText(true);
            information.getStyleClass().add("hint-label");
            details.getChildren().add(information);
            fenetre.setHeight(hauteurFenetre(480));
            return;
        }

        try {
            String contenu = String.format(Locale.ROOT,
                    "pharma-pay://commande/%d?ref=%s&montant=%.0f&moyen=%s",
                    paiement.getIdLot(), paiement.getReference(),
                    paiement.getMontant(), paiement.getMoyen());
            File fichierQr = QrCodeUtil.genererPng(contenu, 230);
            fenetre.setOnHidden(e -> {
                if (!fichierQr.delete()) {
                    fichierQr.deleteOnExit();
                }
            });

            ImageView imageQr = new ImageView(new Image(fichierQr.toURI().toString()));
            imageQr.setFitWidth(230);
            imageQr.setFitHeight(230);
            imageQr.setPreserveRatio(true);

            Label simulation = new Label(
                    "Simulation de démonstration : ce QR code n'est pas un vrai paiement "
                            + "Wave ou Orange Money.");
            simulation.setWrapText(true);
            simulation.getStyleClass().add("hint-label");

            Button simuler = new Button("Simuler le paiement");
            simuler.getStyleClass().add("btn-primary");
            simuler.setOnAction(e -> {
                try {
                    paiementService.confirmerParSimulation(paiement.getReference());
                    AlertUtil.succes("Paiement confirmé. Votre facture est maintenant payée.");
                    succes.run();
                    fenetre.close();
                } catch (DAOException ex) {
                    AlertUtil.erreur(ex.getMessage());
                }
            });

            details.getChildren().addAll(imageQr, simulation, simuler);
            fenetre.setHeight(hauteurFenetre(720));
        } catch (IOException ex) {
            Label erreur = new Label("Impossible de générer le QR code : " + ex.getMessage());
            erreur.setWrapText(true);
            erreur.getStyleClass().add("hint-label");
            details.getChildren().add(erreur);
        }
    }

    private static double hauteurFenetre(double hauteurSouhaitee) {
        double hauteurEcran = Screen.getPrimary().getVisualBounds().getHeight();
        return Math.max(360, Math.min(hauteurSouhaitee, hauteurEcran - 100));
    }

    private static String formaterMontant(double montant) {
        return String.format(Locale.FRENCH, "%,.0f FCFA", montant);
    }
}

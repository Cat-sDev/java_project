package application.util;

import application.exception.DAOException;
import application.service.OrdonnanceService;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;

/**
 * Fenêtre d'envoi direct d'une ordonnance, sans sélection de médicament.
 */
public final class OrdonnanceDialog {

    private OrdonnanceDialog() {}

    public static void envoyer(Window proprietaire, Runnable surSucces) {
        OrdonnanceService ordonnanceService = new OrdonnanceService();
        ObjectProperty<File> fichierChoisi = new SimpleObjectProperty<>();

        Stage fenetre = new Stage();
        if (proprietaire != null) {
            fenetre.initOwner(proprietaire);
        }
        fenetre.initModality(Modality.APPLICATION_MODAL);
        fenetre.setTitle("Envoyer une ordonnance");
        fenetre.setResizable(false);

        Label titre = new Label("Envoyer mon ordonnance");
        titre.getStyleClass().add("form-title");

        Label sousTitre = new Label(
                "Le pharmacien consultera votre ordonnance et choisira lui-même "
                        + "les médicaments à préparer.");
        sousTitre.getStyleClass().add("form-subtitle");
        sousTitre.setWrapText(true);

        Label consigne = new Label("Formats acceptés : PDF, JPG ou PNG — 5 Mo maximum.");
        consigne.getStyleClass().add("hint-label");
        consigne.setWrapText(true);

        Label nomFichier = new Label("Aucun fichier sélectionné");
        nomFichier.getStyleClass().add("hint-label");
        nomFichier.setWrapText(true);

        Button choisir = new Button("Choisir un fichier");
        choisir.getStyleClass().add("btn-secondary");

        Button retirer = new Button("Retirer");
        retirer.getStyleClass().add("btn-secondary");
        retirer.setDisable(true);

        FileChooser selecteur = new FileChooser();
        selecteur.setTitle("Choisir l'ordonnance");
        selecteur.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Ordonnances (PDF, JPG, PNG)",
                        "*.pdf", "*.jpg", "*.jpeg", "*.png"),
                new FileChooser.ExtensionFilter("Tous les fichiers", "*.*"));

        choisir.setOnAction(e -> {
            File fichier = selecteur.showOpenDialog(fenetre);
            if (fichier != null) {
                fichierChoisi.set(fichier);
                nomFichier.setText(fichier.getName());
                retirer.setDisable(false);
            }
        });
        retirer.setOnAction(e -> {
            fichierChoisi.set(null);
            nomFichier.setText("Aucun fichier sélectionné");
            retirer.setDisable(true);
        });

        HBox actionsFichier = new HBox(8, choisir, retirer);

        Button envoyer = new Button("Envoyer l'ordonnance");
        envoyer.getStyleClass().add("btn-primary");
        envoyer.setDisable(true);
        fichierChoisi.addListener((obs, ancien, nouveau) ->
                envoyer.setDisable(nouveau == null));

        Button annuler = new Button("Annuler");
        annuler.getStyleClass().add("btn-secondary");
        annuler.setOnAction(e -> fenetre.close());

        envoyer.setOnAction(e -> {
            try {
                ordonnanceService.envoyer(fichierChoisi.get());
                AlertUtil.succes("Votre ordonnance a été envoyée au pharmacien.");
                if (surSucces != null) surSucces.run();
                fenetre.close();
            } catch (DAOException ex) {
                AlertUtil.erreur(ex.getMessage());
            }
        });

        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox barrePied = new HBox(10, espace, annuler, envoyer);
        barrePied.setAlignment(Pos.CENTER_RIGHT);

        VBox racine = new VBox(12,
                titre, sousTitre,
                new VBox(6, consigne, nomFichier, actionsFichier),
                barrePied);
        racine.setPadding(new Insets(22));
        racine.getStyleClass().add("root-app");

        Scene scene = new Scene(racine, 540, 330);
        SceneUtil.appliquerCss(racine, SceneUtil.BASE_FXML + "public_home.fxml");
        SceneUtil.appliquerCss(scene, SceneUtil.BASE_FXML + "public_home.fxml");

        fenetre.setScene(scene);
        fenetre.showAndWait();
    }
}

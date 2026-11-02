package application.util;

import application.exception.DAOException;
import application.model.Reservation;
import application.service.ReservationService;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class PanierDialog {

    private PanierDialog() {}

    public static void ouvrir(Window proprietaire, Runnable surMiseAJour) {
        Runnable miseAJour = surMiseAJour != null ? surMiseAJour : () -> {};
        List<Reservation> panier = PanierClient.lignes();
        ReservationService reservationService = new ReservationService();

        Stage fenetre = new Stage();
        if (proprietaire != null) {
            fenetre.initOwner(proprietaire);
        }
        fenetre.initModality(Modality.APPLICATION_MODAL);
        fenetre.setTitle("Mon panier");

        VBox contenu = new VBox(10);
        contenu.setPadding(new Insets(0, 2, 0, 0));

        Label titre = new Label("Mon panier");
        titre.getStyleClass().add("form-title");
        int nombreLignes = panier.size();
        Label sousTitre = new Label(nombreLignes == 0
                ? "Aucun article sélectionné"
                : nombreLignes + (nombreLignes > 1 ? " articles sélectionnés" : " article sélectionné"));
        sousTitre.getStyleClass().add("form-subtitle");
        VBox entete = new VBox(4, titre, sousTitre);

        VBox etatVide = new VBox(6);
        etatVide.setPadding(new Insets(22));
        etatVide.getStyleClass().add("panier-vide");

        Label total = new Label();
        total.getStyleClass().add("medicine-price");
        Runnable majTotal = () -> total.setText("Total : " + String.format(Locale.FRENCH, "%,.0f FCFA",
                panier.stream()
                        .mapToDouble(ligne -> ligne.getMedicament().getPrixDeVenteMedicament() * ligne.getQuantite())
                        .sum()));

        if (panier.isEmpty()) {
            Label videTitre = new Label("Votre panier est vide");
            videTitre.getStyleClass().add("section-title");
            Label videAide = new Label("Parcourez le catalogue pour ajouter un médicament.");
            videAide.getStyleClass().add("hint-label");
            videAide.setWrapText(true);
            etatVide.getChildren().addAll(videTitre, videAide);
        } else {
            for (Reservation ligne : new ArrayList<>(panier)) {
                HBox rangee = new HBox(10);
                Label nom = new Label(ligne.getMedicament().getNomMedicament());
                nom.setWrapText(true);
                HBox.setHgrow(nom, Priority.ALWAYS);

                TextField champQuantite = new TextField(String.valueOf(ligne.getQuantite()));
                champQuantite.setPrefWidth(64);
                champQuantite.getStyleClass().add("input-control");
                champQuantite.setTextFormatter(new TextFormatter<>(change ->
                        change.getControlNewText().matches("\\d{0,4}") ? change : null));
                champQuantite.textProperty().addListener((obs, ancien, nouveau) -> {
                    try {
                        int quantite = Integer.parseInt(nouveau);
                        if (quantite > 0) {
                            ligne.setQuantite(quantite);
                            miseAJour.run();
                            majTotal.run();
                        }
                    } catch (NumberFormatException ignored) {
                    }
                });

                Button retirer = new Button("Retirer");
                retirer.getStyleClass().add("btn-secondary");
                retirer.setOnAction(e -> {
                    panier.remove(ligne);
                    miseAJour.run();
                    fenetre.close();
                    ouvrir(proprietaire, miseAJour);
                });

                rangee.getChildren().addAll(nom, champQuantite, retirer);
                contenu.getChildren().add(rangee);
            }
        }
        majTotal.run();

        ObjectProperty<File> ordonnance = new SimpleObjectProperty<>();
        VBox sectionOrdonnance = new VBox(6);
        if (!panier.isEmpty()) {
            boolean ordonnanceRequise = panier.stream()
                    .anyMatch(ligne -> "Ordonnance".equals(ligne.getMedicament().getTypeVente()));
            Label consigne = new Label(ordonnanceRequise
                    ? "Ordonnance obligatoire (PDF, JPG ou PNG, 5 Mo max)"
                    : "Ordonnance (facultative) — PDF, JPG ou PNG, 5 Mo max");
            consigne.getStyleClass().add("field-label");
            Label nomFichier = new Label("Aucun fichier sélectionné");
            nomFichier.getStyleClass().add("hint-label");
            Button choisir = new Button("Choisir un fichier");
            choisir.getStyleClass().add("btn-secondary");
            Button retirerFichier = new Button("Retirer le fichier");
            retirerFichier.getStyleClass().add("btn-secondary");
            retirerFichier.setDisable(true);

            FileChooser selecteur = new FileChooser();
            selecteur.setTitle("Choisir l'ordonnance");
            selecteur.getExtensionFilters().addAll(
                    new FileChooser.ExtensionFilter("Ordonnances (PDF, JPG, PNG)",
                            "*.pdf", "*.jpg", "*.jpeg", "*.png"),
                    new FileChooser.ExtensionFilter("Tous les fichiers", "*.*"));
            choisir.setOnAction(e -> {
                File fichier = selecteur.showOpenDialog(fenetre);
                if (fichier != null) {
                    ordonnance.set(fichier);
                    nomFichier.setText(fichier.getName());
                    retirerFichier.setDisable(false);
                }
            });
            retirerFichier.setOnAction(e -> {
                ordonnance.set(null);
                nomFichier.setText("Aucun fichier sélectionné");
                retirerFichier.setDisable(true);
            });
            sectionOrdonnance.getChildren().addAll(consigne, nomFichier,
                    new HBox(8, choisir, retirerFichier));
        }

        Button boutonValider = new Button("Valider ma demande");
        boutonValider.getStyleClass().add("btn-primary");
        boutonValider.setOnAction(e -> {
            try {
                reservationService.creerDemande(new ArrayList<>(panier), ordonnance.get());
                AlertUtil.info("Votre demande a été envoyée au pharmacien.");
                panier.clear();
                miseAJour.run();
                fenetre.close();
            } catch (DAOException ex) {
                AlertUtil.erreur(ex.getMessage());
            }
        });

        ScrollPane zoneDefilement = new ScrollPane(contenu);
        zoneDefilement.setFitToWidth(true);
        zoneDefilement.setPrefHeight(240);
        zoneDefilement.getStyleClass().add("main-scroll");
        VBox.setVgrow(zoneDefilement, Priority.ALWAYS);

        HBox barrePied = new HBox(12);
        barrePied.setAlignment(Pos.CENTER_RIGHT);
        if (panier.isEmpty()) {
            Button boutonFermer = new Button("Fermer");
            boutonFermer.getStyleClass().add("btn-secondary");
            boutonFermer.setOnAction(e -> fenetre.close());
            barrePied.getChildren().add(boutonFermer);
        } else {
            total.setMaxWidth(Double.MAX_VALUE);
            total.setAlignment(Pos.CENTER_RIGHT);
            HBox.setHgrow(total, Priority.ALWAYS);
            barrePied.getChildren().addAll(total, boutonValider);
        }

        VBox racine = panier.isEmpty()
                ? new VBox(14, entete, etatVide, barrePied)
                : new VBox(14, entete, zoneDefilement, sectionOrdonnance, barrePied);
        racine.setPadding(new Insets(20));
        racine.getStyleClass().add("root-app");

        Scene scene = new Scene(racine, 520, panier.isEmpty() ? 320 : 580);
        SceneUtil.appliquerCss(racine, SceneUtil.BASE_FXML + "public_home.fxml");
        SceneUtil.appliquerCss(scene, SceneUtil.BASE_FXML + "public_home.fxml");

        fenetre.setScene(scene);
        fenetre.setResizable(true);
        fenetre.showAndWait();
    }
}

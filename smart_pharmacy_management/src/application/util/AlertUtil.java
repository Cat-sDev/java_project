package application.util;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Popup;
import javafx.stage.PopupWindow;
import javafx.stage.Window;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.Optional;

public final class AlertUtil {

    private static final String FEUILLE_DE_STYLE = "/ressources/com/pharmacy/css/dialog.css";
    private static final double DUREE_TOAST_SECONDES = 4;

    // Un seul message léger à la fois : un nouveau remplace l'ancien.
    private static Popup toastActuel;
    private static SequentialTransition animationToast;

    private AlertUtil() {}

    // ------------------------------------------------------------------ dialogues

    public static void erreur(String message) {
        Log.erreur(message);
        afficher(Alert.AlertType.ERROR, "Erreur", message, "×", "dialog-icone-erreur", "bouton-danger");
    }

    public static void avertissement(String message) {
        Log.info("Avertissement : " + message);
        afficher(Alert.AlertType.WARNING, "Attention", message, "!", "dialog-icone-avertissement", "bouton-principal");
    }

    // Dialogue d'information : à utiliser quand l'utilisateur doit LIRE le message
    // (identifiants à communiquer, chemin d'un fichier exporté...).
    public static void info(String message) {
        Log.info(message);
        afficher(Alert.AlertType.INFORMATION, "Information", message, "i", "dialog-icone-info", "bouton-principal");
    }

    // Retourne true seulement si l'utilisateur choisit explicitement "Oui".
    public static boolean confirmer(String message) {
        ButtonType oui = new ButtonType("Oui", ButtonBar.ButtonData.OK_DONE);
        ButtonType non = new ButtonType("Non", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = creer(Alert.AlertType.CONFIRMATION, "Confirmation", message,
                "?", "dialog-icone-question", oui, non);

        DialogPane pane = alert.getDialogPane();
        Button boutonOui = (Button) pane.lookupButton(oui);
        Button boutonNon = (Button) pane.lookupButton(non);
        boutonOui.getStyleClass().add("bouton-principal");
        // "Non" est le bouton par défaut : appuyer sur Entrée par réflexe ne valide
        // jamais une suppression, un refus ou une attestation d'ordonnance.
        boutonOui.setDefaultButton(false);
        boutonNon.setDefaultButton(true);

        Optional<ButtonType> resultat = alert.showAndWait();
        return resultat.isPresent() && resultat.get() == oui;
    }

    private static void afficher(Alert.AlertType type, String titre, String message,
                                 String symbole, String classeIcone, String classeBouton) {
        ButtonType ok = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        Alert alert = creer(type, titre, message, symbole, classeIcone, ok);
        alert.getDialogPane().lookupButton(ok).getStyleClass().add(classeBouton);
        alert.showAndWait();
    }

    private static Alert creer(Alert.AlertType type, String titre, String message,
                               String symbole, String classeIcone, ButtonType... boutons) {
        Alert alert = new Alert(type, message, boutons);
        alert.setTitle(titre);
        alert.setHeaderText(null);                       // plus de titre en double
        alert.setGraphic(creerIcone(symbole, classeIcone));

        Window proprietaire = fenetreActive();
        if (proprietaire != null) {
            alert.initOwner(proprietaire);               // centrée sur la fenêtre en cours
        }

        DialogPane pane = alert.getDialogPane();
        pane.setMinWidth(380);
        pane.setPrefWidth(440);
        ajouterFeuilleDeStyle(pane);
        return alert;
    }

    // ------------------------------------------------------------------ saisie

    /**
     * Dialogue de saisie d'un texte, habillé comme le reste de l'application.
     * Remplace les TextInputDialog bruts (catégorie, stock) qui gardaient
     * l'habillage JavaFX par défaut.
     */
    public static Optional<String> saisieTexte(String titre, String consigne, String valeurInitiale) {
        TextField champ = new TextField(valeurInitiale == null ? "" : valeurInitiale);
        champ.getStyleClass().add("input-control");
        champ.setPrefColumnCount(30);

        Label etiquette = new Label(consigne);
        etiquette.getStyleClass().add("dialog-champ-label");
        etiquette.setWrapText(true);

        VBox contenu = new VBox(8, etiquette, champ);
        contenu.getStyleClass().add("dialog-contenu");

        ButtonType valider = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        ButtonType annuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);

        Dialog<String> dialogue = new Dialog<>();
        dialogue.setTitle(titre);
        dialogue.setHeaderText(null);

        DialogPane pane = dialogue.getDialogPane();
        pane.setContent(contenu);
        pane.getButtonTypes().addAll(valider, annuler);
        pane.setMinWidth(440);
        pane.setPrefWidth(480);

        Button boutonOk = (Button) pane.lookupButton(valider);
        boutonOk.getStyleClass().add("bouton-principal");
        // On ne valide pas une saisie vide.
        boutonOk.setDisable(valeurInitiale == null || valeurInitiale.isBlank());
        champ.textProperty().addListener((obs, ancien, nouveau) ->
                boutonOk.setDisable(nouveau == null || nouveau.isBlank()));
        champ.setOnAction(e -> boutonOk.fire());   // Entrée valide le dialogue

        // Sans convertisseur, showAndWait() renverrait un ButtonType (ClassCastException côté appelant).
        dialogue.setResultConverter(bouton -> bouton == valider ? champ.getText().trim() : null);

        ajouterFeuilleDeStyle(pane);
        Platform.runLater(champ::requestFocus);

        Window proprietaire = fenetreActive();
        if (proprietaire != null) {
            dialogue.initOwner(proprietaire);
        }
        return dialogue.showAndWait();
    }

    /**
     * Dialogue d'information contenant un contenu riche (tableau de mouvements,
     * liste...). Le contenu utilise les classes du design system ("data-table"...).
     */
    public static void information(String titre, String sousTitre, Node contenu) {
        VBox corps = new VBox(10);
        corps.getStyleClass().add("dialog-contenu");

        if (sousTitre != null && !sousTitre.isBlank()) {
            Label etiquette = new Label(sousTitre);
            etiquette.getStyleClass().add("dialog-soustitre");
            etiquette.setWrapText(true);
            corps.getChildren().add(etiquette);
        }
        corps.getChildren().add(contenu);

        Dialog<Void> dialogue = new Dialog<>();
        dialogue.setTitle(titre);
        dialogue.setHeaderText(null);

        DialogPane pane = dialogue.getDialogPane();
        pane.setContent(corps);
        pane.getButtonTypes().add(ButtonType.CLOSE);
        pane.setMinWidth(520);
        pane.setPrefWidth(640);

        Button boutonFermer = (Button) pane.lookupButton(ButtonType.CLOSE);
        if (boutonFermer != null) {
            boutonFermer.getStyleClass().add("bouton-principal");
        }

        ajouterFeuilleDeStyle(pane);

        Window proprietaire = fenetreActive();
        if (proprietaire != null) {
            dialogue.initOwner(proprietaire);
        }
        dialogue.showAndWait();
    }

    private static void ajouterFeuilleDeStyle(DialogPane pane) {
        URL css = AlertUtil.class.getResource(FEUILLE_DE_STYLE);
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
        ParametresAffichage.appliquer(pane);
    }

    private static Node creerIcone(String symbole, String classe) {
        String trace = switch (symbole) {
            case "×" -> "M7 7l10 10 M17 7 7 17";
            case "!" -> "M12 3 2.6 20h18.8L12 3Z M12 9v5 M12 17.5v.1";
            case "i" -> "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18Z M12 11v6 M12 7.4v.1";
            default -> "M9.4 9a2.7 2.7 0 1 1 4.3 2.2c-1 .7-1.7 1.3-1.7 2.8 M12 17.6v.1";
        };
        SVGPath glyphe = new SVGPath();
        glyphe.setContent(trace);
        glyphe.getStyleClass().add("dialog-icone-glyph");

        StackPane icone = new StackPane(glyphe);
        icone.getStyleClass().addAll("dialog-icone", classe);
        return icone;
    }

    // ------------------------------------------------------------------ notification légère

    // Message de réussite non bloquant, affiché en bas de la fenêtre principale.
    // Pas d'interaction : il ne gêne jamais un clic et disparaît seul.
    public static void succes(String message) {
        Log.info(message);
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> succes(message));
            return;
        }

        Window principale = fenetrePrincipale();
        if (principale == null) {          // aucune fenêtre où l'afficher
            info(message);
            return;
        }
        fermerToast();

        Label texte = new Label(message);
        texte.setWrapText(true);
        texte.setMaxWidth(420);
        texte.getStyleClass().add("toast-texte");

        StackPane contenu = new StackPane(texte);
        contenu.getStyleClass().add("toast");
        contenu.setMouseTransparent(true);
        contenu.setOpacity(0);
        URL css = AlertUtil.class.getResource(FEUILLE_DE_STYLE);
        if (css != null) {
            contenu.getStylesheets().add(css.toExternalForm());
        }

        Popup popup = new Popup();
        popup.setAutoFix(true);
        popup.getContent().add(contenu);
        // La taille n'est connue qu'une fois la fenêtre affichée : on centre à ce moment-là.
        popup.setOnShown(e -> {
            popup.setX(principale.getX() + (principale.getWidth() - popup.getWidth()) / 2);
            popup.setY(principale.getY() + principale.getHeight() - popup.getHeight() - 48);
        });
        popup.show(principale);

        FadeTransition apparition = new FadeTransition(Duration.millis(200), contenu);
        apparition.setToValue(1);
        PauseTransition attente = new PauseTransition(Duration.seconds(DUREE_TOAST_SECONDES));
        FadeTransition disparition = new FadeTransition(Duration.millis(300), contenu);
        disparition.setToValue(0);

        SequentialTransition sequence = new SequentialTransition(apparition, attente, disparition);
        sequence.setOnFinished(e -> popup.hide());
        toastActuel = popup;
        animationToast = sequence;
        sequence.play();
    }

    private static void fermerToast() {
        if (animationToast != null) animationToast.stop();
        if (toastActuel != null) toastActuel.hide();
        animationToast = null;
        toastActuel = null;
    }

    // ------------------------------------------------------------------ fenêtres

    // Fenêtre qui a le focus (sinon la dernière ouverte). Les popups sont exclus :
    // le message léger affiché ne doit jamais devenir le "propriétaire" d'un dialogue.
    private static Window fenetreActive() {
        List<Window> visibles = Window.getWindows().stream()
                .filter(Window::isShowing)
                .filter(w -> !(w instanceof PopupWindow))
                .toList();
        return visibles.stream()
                .filter(Window::isFocused)
                .findFirst()
                .orElse(visibles.isEmpty() ? null : visibles.get(visibles.size() - 1));
    }

    // Première fenêtre ouverte = la fenêtre principale. Le message de réussite y reste
    // affiché même si le formulaire qui l'a déclenché se ferme juste après.
    private static Window fenetrePrincipale() {
        return Window.getWindows().stream()
                .filter(Window::isShowing)
                .filter(w -> !(w instanceof PopupWindow))
                .findFirst()
                .orElse(null);
    }
}
package application.util;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Window;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.Instant;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

/**
 * Veille de session : ferme la session d'un administrateur ou d'un pharmacien
 * après un délai sans aucune interaction avec l'application.
 *
 * Un préavis de 30 secondes est affiché avant la fermeture. L'utilisateur peut
 * cliquer sur « Rester connecté » pour relancer le délai.
 *
 * Le chronomètre tourne sur le thread JavaFX (Timeline) : on peut donc afficher
 * la fenêtre et changer de page sans Platform.runLater.
 *
 * Plusieurs instances : tout l'état (dernière activité, chronomètre, fenêtre
 * d'alerte) vit en mémoire dans le processus courant. Il n'est écrit ni dans
 * les Preferences Java, ni en base. Deux instances lancées en parallèle ont
 * donc chacune leur veille et leur session, sans interférence.
 */
public final class VeilleSession {

    private static final long PREAVIS_SECONDES = 30;
    private static final long DUREE_SECONDES = lireDureeSecondes();

    private static Instant derniereActivite = Instant.now();
    private static long dernierNano = System.nanoTime();

    private static Timeline timeline;
    private static Runnable actionDeconnexion;
    private static Window proprietaire;

    private static Alert alerte;
    private static Label labelCompteARebours;

    private VeilleSession() {}

    /**
     * Démarre la veille de cette instance.
     *
     * @param fenetre           fenêtre principale de l'instance : elle porte l'alerte
     *                          et permet de ne jamais viser une autre instance.
     * @param actionDeconnexion appelée quand le délai est dépassé.
     */
    public static void demarrer(Window fenetre, Runnable actionDeconnexion) {
        VeilleSession.actionDeconnexion = actionDeconnexion;
        proprietaire = fenetre;
        fermerPreavis();
        reinitialiser();

        if (timeline == null) {
            timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> verifier()));
            timeline.setCycleCount(Timeline.INDEFINITE);
        }
        timeline.playFromStart();
    }

    /** Arrête la veille (déconnexion, fermeture de l'application). */
    public static void arreter() {
        actionDeconnexion = null;
        proprietaire = null;
        fermerPreavis();
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
        reinitialiser();
    }

    /** Enregistre une interaction de l'utilisateur et relance le délai. */
    public static void signalerActivite() {
        if (actionDeconnexion == null) {
            return;
        }
        reinitialiser();
        if (Platform.isFxApplicationThread()) {
            fermerPreavis();
        } else {
            Platform.runLater(VeilleSession::fermerPreavis);
        }
    }

    /** Durée de la veille, en texte lisible ("3 minutes", "45 secondes"). */
    public static String dureeTexte() {
        if (DUREE_SECONDES % 60 == 0) {
            long minutes = DUREE_SECONDES / 60;
            return minutes + (minutes > 1 ? " minutes" : " minute");
        }
        return DUREE_SECONDES + " secondes";
    }

    // ------------------------------------------------------------------ interne

    private static void verifier() {
        if (actionDeconnexion == null) {
            return;
        }

        long restant = secondesRestantes();

        if (restant <= 0) {
            deconnecterMaintenant();
            return;
        }
        if (restant <= PREAVIS_SECONDES) {
            if (alerte == null) {
                afficherPreavis();
            }
            majCompteARebours(restant);
        } else {
            fermerPreavis();
        }
    }

    private static long secondesRestantes() {
        long parNano = TimeUnit.NANOSECONDS.toSeconds(System.nanoTime() - dernierNano);
        long parHorloge = java.time.Duration.between(derniereActivite, Instant.now()).getSeconds();
        // Le plus grand des deux : nanoTime ne compte pas la mise en veille de la
        // machine, Instant.now() la compte.
        long ecoule = Math.max(parNano, parHorloge);
        if (ecoule < 0) {
            ecoule = 0;
        }
        return DUREE_SECONDES - ecoule;
    }

    private static void reinitialiser() {
        derniereActivite = Instant.now();
        dernierNano = System.nanoTime();
    }

    private static void deconnecterMaintenant() {
        Runnable action = actionDeconnexion;
        arreter();
        if (action != null) {
            // On est dans un pulse d'animation (Tick de la Timeline). JavaFX
            // interdit Dialog.showAndWait() à cet instant : le message d'information
            // de la déconnexion planterait. runLater sort du pulse.
            Platform.runLater(action);
        }
    }

    private static void afficherPreavis() {
        ButtonType rester = new ButtonType("Rester connecté", ButtonBar.ButtonData.OK_DONE);
        ButtonType quitter = new ButtonType("Se déconnecter", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Session inactive");
        a.setHeaderText(null);
        a.setResizable(false);
        a.initModality(Modality.NONE);

        labelCompteARebours = new Label();
        labelCompteARebours.setWrapText(true);
        labelCompteARebours.setMaxWidth(420);

        VBox corps = new VBox(labelCompteARebours);
        a.getDialogPane().setContent(corps);
        a.getButtonTypes().setAll(rester, quitter);

        DialogPane pane = a.getDialogPane();
        pane.setMinWidth(400);
        URL css = VeilleSession.class.getResource("/ressources/com/pharmacy/css/dialog.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
        ParametresAffichage.appliquer(pane);

        Button boutonRester = (Button) pane.lookupButton(rester);
        boutonRester.getStyleClass().add("bouton-principal");
        boutonRester.setDefaultButton(true);
        boutonRester.setOnAction(e -> {
            fermerPreavis();
            reinitialiser();
        });

        Button boutonQuitter = (Button) pane.lookupButton(quitter);
        boutonQuitter.getStyleClass().add("bouton-danger");
        boutonQuitter.setOnAction(e -> {
            fermerPreavis();
            deconnecterMaintenant();
        });

        // Fermer la fenêtre par la croix vaut « rester connecté ».
        a.setOnHidden(e -> {
            if (alerte == a) {
                fermerPreavis();
                reinitialiser();
            }
        });

        Window owner = proprietaire != null && proprietaire.isShowing()
                ? proprietaire
                : fenetrePrincipale();
        if (owner != null) {
            a.initOwner(owner);
        }

        alerte = a;
        a.show();
        majCompteARebours(secondesRestantes());
    }

    private static void majCompteARebours(long restant) {
        if (labelCompteARebours == null) {
            return;
        }
        String secondes = restant > 1 ? "secondes" : "seconde";
        labelCompteARebours.setText(
                "Aucune activité détectée. La session se fermera dans "
                        + Math.max(restant, 0) + " " + secondes + ".");
    }

    private static void fermerPreavis() {
        if (alerte != null) {
            Alert a = alerte;
            alerte = null;
            labelCompteARebours = null;
            a.close();
        }
    }

    private static Window fenetrePrincipale() {
        List<Window> visibles = Window.getWindows().stream()
                .filter(Window::isShowing)
                .toList();
        return visibles.isEmpty() ? null : visibles.get(0);
    }

    /**
     * Durée lue d'abord dans la propriété système, puis dans dao.properties.
     * La propriété système permet de lancer une instance avec sa propre durée :
     * java -Dsession.inactivite.minutes=10 ...
     */
    private static long lireDureeSecondes() {
        String valeur = System.getProperty("session.inactivite.minutes");
        if (valeur == null || valeur.isBlank()) {
            Properties props = new Properties();
            try (InputStream in = VeilleSession.class.getResourceAsStream("/dao.properties")) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException e) {
                // Pas bloquant : on garde la durée par défaut.
            }
            valeur = props.getProperty("session.inactivite.minutes", "3");
        }
        try {
            double minutes = Double.parseDouble(valeur.trim());
            long secondes = Math.round(minutes * 60);
            // Une veille de moins de 10 secondes serait inutilisable.
            return Math.max(secondes, 10);
        } catch (NumberFormatException e) {
            return 180;
        }
    }
}

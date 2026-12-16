package application.util;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.InputEvent;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.net.URL;
import java.util.Map;

public final class SceneUtil {

    public static final String BASE_FXML = "/ressources/com/pharmacy/fxml/";
    public static final String BASE_CSS = "/ressources/com/pharmacy/css/";

    public static final double LARGEUR = 1480;
    public static final double HAUTEUR = 1000;

    private static final double MARGE_ECRAN = 56;
    private static final double LARGEUR_MIN = 960;
    private static final double HAUTEUR_MIN = 640;

    private static final String CSS_PAR_DEFAUT = "style.css";
    private static final String CSS_CONNEXION = "login.css";
    private static final String CSS_PUBLIC = "public.css";

    private static final Map<String, String> CSS_PAR_FXML = Map.ofEntries(
            Map.entry("login.fxml", CSS_CONNEXION),
            Map.entry("register.fxml", CSS_CONNEXION),
            Map.entry("mot_de_passe_oublie.fxml", CSS_CONNEXION),
            Map.entry("nouveau_mot_de_passe.fxml", CSS_CONNEXION),
            Map.entry("public_home.fxml", CSS_PUBLIC),
            Map.entry("catalogue_client.fxml", CSS_PUBLIC),
            Map.entry("stock.fxml","stock.css"),
            Map.entry("medicament.fxml", "medicament.css"),
            Map.entry("medicamentForm.fxml", "medicament.css"),
            Map.entry("fournisseur.fxml", "fournisseur.css"),
            Map.entry("fournisseurForm.fxml", "fournisseur.css"),
            Map.entry("historique_client.fxml", CSS_PAR_DEFAUT),
            Map.entry("facture.fxml", CSS_PAR_DEFAUT)
    );

    private SceneUtil() {}

    public static String cssPour(String cheminFxml) {
        String nomFichier = cheminFxml.substring(cheminFxml.lastIndexOf('/') + 1);
        return CSS_PAR_FXML.getOrDefault(nomFichier, CSS_PAR_DEFAUT);
    }

    public static Parent charger(String cheminFxml) throws IOException {
        Log.page("Chargement de l'interface : " + nomFichier(cheminFxml));
        FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(cheminFxml));
        Parent root = loader.load();
        appliquerCss(root, cheminFxml);
        ParametresAffichage.appliquer(root);
        return root;
    }

    public static void appliquerCss(Parent root, String cheminFxml) {
        URL css = SceneUtil.class.getResource(BASE_CSS + cssPour(cheminFxml));
        if (css != null) {
            root.getStylesheets().add(css.toExternalForm());
        }
    }

    public static void appliquerCss(Scene scene, String cheminFxml) {
        URL css = SceneUtil.class.getResource(BASE_CSS + cssPour(cheminFxml));
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        ParametresAffichage.appliquer(scene);
    }

    /**
     * Prépare une fenêtre modale avec le même habillage que les écrans
     * de l'application : le CSS est appliqué au nœud ET à la scène.
     */
    public static Stage fenetreModale(Parent root, String cheminFxml, String titre,
                                      Window proprietaire, double largeur, double hauteur) {
        Rectangle2D ecran = Screen.getPrimary().getVisualBounds();
        double largeurScene = Math.min(largeur, ecran.getWidth() - MARGE_ECRAN);
        double hauteurScene = Math.min(hauteur, ecran.getHeight() - MARGE_ECRAN);
        Scene scene = new Scene(root, largeurScene, hauteurScene);
        installerVeille(scene);
        appliquerCss(root, cheminFxml);
        appliquerCss(scene, cheminFxml);

        Stage fenetre = new Stage();
        if (proprietaire != null) {
            fenetre.initOwner(proprietaire);
        }
        fenetre.initModality(Modality.APPLICATION_MODAL);
        fenetre.setTitle(titre);
        fenetre.setScene(scene);
        return fenetre;
    }

    public static Scene scene(Parent root) {
        Rectangle2D ecran = Screen.getPrimary().getVisualBounds();
        double largeur = Math.min(LARGEUR, Math.max(LARGEUR_MIN, ecran.getWidth() - MARGE_ECRAN));
        double hauteur = Math.min(HAUTEUR, Math.max(HAUTEUR_MIN, ecran.getHeight() - MARGE_ECRAN));
        ParametresAffichage.appliquer(root);
        Scene scene = new Scene(root, largeur, hauteur);
        installerVeille(scene);
        return scene;
    }

    /**
     * Toute interaction (souris, clavier, molette) sur une scène de
     * l'application relance le délai de la veille de session.
     * Les dialogues et alertes ont leur propre scène : ils ne comptent pas.
     */
    private static void installerVeille(Scene scene) {
        scene.addEventFilter(InputEvent.ANY, e -> VeilleSession.signalerActivite());
    }

    public static void afficher(Stage stage, String cheminFxml, String titre) throws IOException {
        Log.page("Ouverture de la fenêtre : \"" + titre + "\" (" + nomFichier(cheminFxml) + ")");
        Parent root = charger(cheminFxml);
        Scene scene = scene(root);
        appliquerCss(scene, cheminFxml);
        stage.setScene(scene);
        stage.setTitle(titre);
    }

    private static String nomFichier(String cheminFxml) {
        return cheminFxml.substring(cheminFxml.lastIndexOf('/') + 1);
    }

    /**
     * Fenêtre qui contient le nœud, ou null si le nœud n'est pas encore
     * attaché à une scène (cas d'un initialize() de contrôleur).
     */
    public static Stage stageDe(Node noeud) {
        if (noeud == null || noeud.getScene() == null) {
            return null;
        }
        return (Stage) noeud.getScene().getWindow();
    }
}

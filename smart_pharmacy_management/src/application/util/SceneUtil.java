package application.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Map;

public final class SceneUtil {

    public static final String BASE_FXML = "/ressources/com/pharmacy/fxml/";
    public static final String BASE_CSS = "/ressources/com/pharmacy/css/";

    public static final double LARGEUR = 1480;
    public static final double HAUTEUR = 1000;

    private static final String CSS_PAR_DEFAUT = "style.css";
    private static final String CSS_CONNEXION = "login.css";
    private static final String CSS_PUBLIC = "public.css";

    private static final Map<String, String> CSS_PAR_FXML = Map.ofEntries(
            Map.entry("login.fxml", CSS_CONNEXION),
            Map.entry("register.fxml", CSS_CONNEXION),
            Map.entry("public_home.fxml", CSS_PUBLIC),
            Map.entry("stock.fxml","stock.css"),
            Map.entry("medicament.fxml", "medicament.css"),
            Map.entry("medicamentForm.fxml", "medicament.css"),
            Map.entry("fournisseur.fxml", "fournisseur.css"),
            Map.entry("fournisseurForm.fxml", "fournisseur.css"),
            Map.entry("historique.fxml", CSS_PUBLIC),
            Map.entry("historique_client.fxml", CSS_PAR_DEFAUT),
            Map.entry("categorie.fxml", CSS_PAR_DEFAUT),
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
        return root;
    }

    public static void appliquerCss(Parent root, String cheminFxml) {
        URL css = SceneUtil.class.getResource(BASE_CSS + cssPour(cheminFxml));
        if (css != null) {
            root.getStylesheets().add(css.toExternalForm());
        }
    }

    public static Scene scene(Parent root) {
        return new Scene(root, LARGEUR, HAUTEUR);
    }

    public static void afficher(Stage stage, String cheminFxml, String titre) throws IOException {
        Log.page("Ouverture de la fenêtre : \"" + titre + "\" (" + nomFichier(cheminFxml) + ")");
        stage.setScene(scene(charger(cheminFxml)));
        stage.setTitle(titre);
    }

    private static String nomFichier(String cheminFxml) {
        return cheminFxml.substring(cheminFxml.lastIndexOf('/') + 1);
    }

    public static Stage stageDe(Node noeud) {
        return (Stage) noeud.getScene().getWindow();
    }
}

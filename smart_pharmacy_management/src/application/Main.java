package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.scene.Scene;



public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/ressources/com/pharmacy/fxml/fournisseur.fxml"));
        Scene scene = new Scene(root, 1300, 900);
        scene.getStylesheets().add((getClass().getResource("/ressources/com/pharmacy/css/fournisseur.css")).toString());
        stage.setScene(scene);
        stage.setTitle("Connexion");
        stage.show();
    }
	public static void main(String[] args) {
		launch(args);
	}
}
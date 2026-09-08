package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import javafx.scene.Scene;



public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/ressources/com/pharmacy/fxml/main_layout.fxml"));
            Scene scene = new Scene(root, 1400, 900);
            var css = getClass().getResource("/ressources/com/pharmacy/css/medicament.css");
            if (css != null) scene.getStylesheets().add(css.toString());
            stage.setScene(scene);
            stage.setTitle("Connexion");
            stage.show();
        }catch (Exception e){
            e.printStackTrace();
        }

    }
	public static void main(String[] args) {
		launch(args);
//        System.out.println(application.util.PasswordUtil.hacher("admin@3")); sortie hash mot de pass
//        System.out.println("\uD83D\uDFE1 ");
	}
}
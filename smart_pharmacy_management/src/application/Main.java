package application;

import application.service.ExpirationReservations;
import application.util.EmailService;
import application.util.Log;
import application.util.SceneUtil;
import application.util.VeilleSession;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;


public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        EmailService.initialiser();
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/pictures/logo.png")));
        SceneUtil.afficher(stage, SceneUtil.BASE_FXML + "public_home.fxml", "Tawfekh Pharmacie - Espace public");
        stage.show();
        ExpirationReservations.demarrer();
    }

    @Override
    public void stop() {
        ExpirationReservations.arreter();
        VeilleSession.arreter();
    }

    public static void main(String[] args) {
        Thread.setDefaultUncaughtExceptionHandler((thread, erreur) ->
                Log.erreur("Exception non capturée sur le thread \"" + thread.getName() + "\"", erreur));
		launch(args);
//        System.out.println(application.util.PasswordUtil.hacher("admin"));
//        System.out.println("\uD83D\uDFE1 ");
	}
}

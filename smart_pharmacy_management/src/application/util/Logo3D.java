package application.util;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.SceneAntialiasing;
import javafx.scene.SubScene;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Box;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Cylinder;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class Logo3D extends StackPane {

    private static final double TAILLE = 150.0;
    private static final String CHEMIN_MODELE = "/pictures/models/logo_pilule.obj";

    private final PhongMaterial materiauCapsuleVerte = materiauCapsuleVerte();
    private final PhongMaterial materiauCapsuleIvoire = materiauCapsuleIvoire();
    private final PhongMaterial materiauAnneauOr = materiauAnneauOr();
    private final PhongMaterial materiauComprime = materiauComprime();
    private final PhongMaterial materiauScore = materiauScore();
    private final List<Animation> animations = new ArrayList<>();

    public Logo3D() {
        getStyleClass().add("auth-logo-3d");
        setAlignment(Pos.CENTER);
        setPrefSize(TAILLE, TAILLE);
        setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setPickOnBounds(false);

        Circle halo = creerHalo();
        Ellipse ombre = creerOmbre();

        Group monde = new Group();
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(3000.0);
        camera.setFieldOfView(30.0);
        camera.setTranslateZ(-420.0);

        AmbientLight ambiante = new AmbientLight(Color.color(0.52, 0.62, 0.57));
        PointLight cle = new PointLight(Color.color(1.0, 0.96, 0.86));
        cle.setTranslateX(-190.0);
        cle.setTranslateY(-170.0);
        cle.setTranslateZ(-280.0);
        PointLight remplissage = new PointLight(Color.color(0.55, 0.85, 0.72));
        remplissage.setTranslateX(190.0);
        remplissage.setTranslateY(130.0);
        remplissage.setTranslateZ(-160.0);
        PointLight contour = new PointLight(Color.color(0.80, 0.86, 0.82));
        contour.setTranslateX(0.0);
        contour.setTranslateY(0.0);
        contour.setTranslateZ(220.0);

        Group modele = chargerModele();
        Rotate inclinaison = new Rotate(-22.0, Rotate.X_AXIS);
        Rotate rotation = new Rotate(-28.0, Rotate.Y_AXIS);

        Group groupeInclinaison = new Group(modele);
        groupeInclinaison.getTransforms().add(inclinaison);
        Group groupeRotation = new Group(groupeInclinaison);
        groupeRotation.getTransforms().add(rotation);
        Group groupeFlottant = new Group(groupeRotation);

        monde.getChildren().addAll(camera, ambiante, cle, remplissage, contour, groupeFlottant);

        SubScene sousScene = new SubScene(monde, TAILLE, TAILLE, true, SceneAntialiasing.BALANCED);
        sousScene.setFill(Color.TRANSPARENT);
        sousScene.setCamera(camera);
        sousScene.widthProperty().bind(widthProperty());
        sousScene.heightProperty().bind(heightProperty());

        getChildren().addAll(halo, ombre, sousScene);

        animer(sousScene, modele, groupeFlottant, rotation, inclinaison, halo);

        sceneProperty().addListener((observable, ancienneScene, nouvelleScene) -> {
            if (nouvelleScene == null) {
                animations.forEach(Animation::stop);
            } else {
                animations.forEach(Animation::play);
            }
        });
    }

    private Group chargerModele() {
        Group modele;
        try {
            URL ressource = Logo3D.class.getResource(CHEMIN_MODELE);
            if (ressource == null) {
                throw new IllegalStateException("Ressource absente : " + CHEMIN_MODELE);
            }
            modele = ObjModelLoader.load(ressource, Map.of(
                    "capsule_green", materiauCapsuleVerte,
                    "capsule_white", materiauCapsuleIvoire,
                    "band", materiauAnneauOr,
                    "tablet", materiauComprime,
                    "score", materiauScore
            ));
        } catch (Exception e) {
            Log.erreur("Impossible de charger le logo 3D, utilisation du modèle de secours.", e);
            modele = modeleDeSecours();
        }
        centrer(modele);
        return modele;
    }

    private static void centrer(Group modele) {
        Bounds limites = modele.getBoundsInLocal();
        modele.setTranslateX(-(limites.getMinX() + limites.getMaxX()) / 2.0);
        modele.setTranslateY(-(limites.getMinY() + limites.getMaxY()) / 2.0);
        modele.setTranslateZ(-(limites.getMinZ() + limites.getMaxZ()) / 2.0);
    }

    private Group modeleDeSecours() {
        Cylinder corpsIvoire = new Cylinder(32.0, 38.0, 48);
        corpsIvoire.setRotationAxis(Rotate.Z_AXIS);
        corpsIvoire.setRotate(90.0);
        corpsIvoire.setTranslateX(-19.0);
        corpsIvoire.setMaterial(materiauCapsuleIvoire);

        Sphere boutIvoire = new Sphere(32.0, 48);
        boutIvoire.setTranslateX(-38.0);
        boutIvoire.setMaterial(materiauCapsuleIvoire);

        Cylinder corpsVert = new Cylinder(32.0, 38.0, 48);
        corpsVert.setRotationAxis(Rotate.Z_AXIS);
        corpsVert.setRotate(90.0);
        corpsVert.setTranslateX(19.0);
        corpsVert.setMaterial(materiauCapsuleVerte);

        Sphere boutVert = new Sphere(32.0, 48);
        boutVert.setTranslateX(38.0);
        boutVert.setMaterial(materiauCapsuleVerte);

        Cylinder anneau = new Cylinder(34.0, 10.0, 48);
        anneau.setRotationAxis(Rotate.Z_AXIS);
        anneau.setRotate(90.0);
        anneau.setMaterial(materiauAnneauOr);

        Group capsule = new Group(corpsIvoire, boutIvoire, corpsVert, boutVert, anneau);
        capsule.getTransforms().add(new Rotate(-35.0, Rotate.Z_AXIS));
        capsule.setTranslateX(12.0);
        capsule.setTranslateY(-4.0);

        Cylinder comprime = new Cylinder(52.0, 20.0, 64);
        comprime.setRotationAxis(Rotate.X_AXIS);
        comprime.setRotate(90.0);
        comprime.setMaterial(materiauComprime);

        Box score = new Box(88.0, 5.0, 2.0);
        score.setTranslateZ(-11.0);
        score.setMaterial(materiauScore);

        Group tablette = new Group(comprime, score);
        tablette.getTransforms().add(new Rotate(-20.0, Rotate.Y_AXIS));
        tablette.setTranslateX(-40.0);
        tablette.setTranslateY(28.0);
        tablette.setTranslateZ(-44.0);

        return new Group(capsule, tablette);
    }

    private void animer(SubScene sousScene, Group modele, Group groupeFlottant,
                        Rotate rotation, Rotate inclinaison, Circle halo) {
        Timeline rotationContinue = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(rotation.angleProperty(), -30.0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.seconds(8.5),
                        new KeyValue(rotation.angleProperty(), 30.0, Interpolator.EASE_BOTH))
        );
        rotationContinue.setAutoReverse(true);
        rotationContinue.setCycleCount(Timeline.INDEFINITE);
        animations.add(rotationContinue);

        Timeline balancement = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(inclinaison.angleProperty(), -28.0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.seconds(7.0),
                        new KeyValue(inclinaison.angleProperty(), -16.0, Interpolator.EASE_BOTH))
        );
        balancement.setAutoReverse(true);
        balancement.setCycleCount(Timeline.INDEFINITE);
        animations.add(balancement);

        TranslateTransition flottement = new TranslateTransition(Duration.seconds(4.4), groupeFlottant);
        flottement.setFromY(-6.0);
        flottement.setToY(6.0);
        flottement.setAutoReverse(true);
        flottement.setCycleCount(TranslateTransition.INDEFINITE);
        flottement.setInterpolator(Interpolator.EASE_BOTH);
        animations.add(flottement);

        ScaleTransition apparition = new ScaleTransition(Duration.millis(850.0), modele);
        apparition.setFromX(0.70);
        apparition.setFromY(0.70);
        apparition.setFromZ(0.70);
        apparition.setToX(1.0);
        apparition.setToY(1.0);
        apparition.setToZ(1.0);
        apparition.setInterpolator(Interpolator.EASE_OUT);
        animations.add(apparition);

        FadeTransition fondu = new FadeTransition(Duration.millis(750.0), sousScene);
        fondu.setFromValue(0.0);
        fondu.setToValue(1.0);
        fondu.setInterpolator(Interpolator.EASE_OUT);
        animations.add(fondu);

        ScaleTransition pulsation = new ScaleTransition(Duration.seconds(3.8), halo);
        pulsation.setFromX(0.94);
        pulsation.setFromY(0.94);
        pulsation.setToX(1.06);
        pulsation.setToY(1.06);
        pulsation.setAutoReverse(true);
        pulsation.setCycleCount(ScaleTransition.INDEFINITE);
        pulsation.setInterpolator(Interpolator.EASE_BOTH);
        animations.add(pulsation);
    }

    private Circle creerHalo() {
        Circle halo = new Circle();
        halo.radiusProperty().bind(widthProperty().multiply(0.49));
        halo.setFill(new RadialGradient(
                0.0, 0.0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#d4af37", 0.30)),
                new Stop(0.38, Color.web("#10b981", 0.16)),
                new Stop(0.72, Color.web("#064e3b", 0.08)),
                new Stop(1.0, Color.TRANSPARENT)
        ));
        halo.setMouseTransparent(true);
        return halo;
    }

    private Ellipse creerOmbre() {
        Ellipse ombre = new Ellipse();
        ombre.radiusXProperty().bind(widthProperty().multiply(0.31));
        ombre.radiusYProperty().bind(heightProperty().multiply(0.050));
        ombre.setTranslateY(TAILLE * 0.46);
        ombre.setFill(new RadialGradient(
                0.0, 0.0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#000000", 0.34)),
                new Stop(0.55, Color.web("#000000", 0.16)),
                new Stop(1.0, Color.TRANSPARENT)
        ));
        ombre.setMouseTransparent(true);
        return ombre;
    }

    private static PhongMaterial materiauCapsuleVerte() {
        PhongMaterial materiau = new PhongMaterial(Color.web("#10b981"));
        materiau.setSpecularColor(Color.web("#a7f3d0"));
        materiau.setSpecularPower(90.0);
        return materiau;
    }

    private static PhongMaterial materiauCapsuleIvoire() {
        PhongMaterial materiau = new PhongMaterial(Color.web("#f8fafc"));
        materiau.setSpecularColor(Color.web("#ffffff"));
        materiau.setSpecularPower(80.0);
        return materiau;
    }

    private static PhongMaterial materiauAnneauOr() {
        PhongMaterial materiau = new PhongMaterial(Color.web("#d4af37"));
        materiau.setSpecularColor(Color.web("#fff6cc"));
        materiau.setSpecularPower(120.0);
        return materiau;
    }

    private static PhongMaterial materiauComprime() {
        PhongMaterial materiau = new PhongMaterial(Color.web("#d1fae5"));
        materiau.setSpecularColor(Color.web("#ffffff"));
        materiau.setSpecularPower(50.0);
        return materiau;
    }

    private static PhongMaterial materiauScore() {
        PhongMaterial materiau = new PhongMaterial(Color.web("#064e3b"));
        materiau.setSpecularColor(Color.web("#10b981"));
        materiau.setSpecularPower(30.0);
        return materiau;
    }
}

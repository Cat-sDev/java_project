package application.util;

import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;

public final class LogoPilule extends Region {

    private static final double VIEWBOX = 64.0;

    private static final Color VERT_FONCE = Color.web("#064e3b");
    private static final Color VERT = Color.web("#10b981");
    private static final Color IVOIRE = Color.web("#f8fafc");
    private static final Color MENTHE = Color.web("#d1fae5");
    private static final Color OR = Color.web("#d4af37");
    private static final Color OR_FONCE = Color.web("#a16207");

    private final Group dessin;
    private final Scale echelle = new Scale(1.0, 1.0, 0.0, 0.0);

    public LogoPilule() {
        this(46.0);
    }

    public LogoPilule(double taille) {
        getStyleClass().add("logo-pilule");
        setPrefSize(taille, taille);
        setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setPickOnBounds(false);

        SVGPath capsuleVerte = chemin(
                "M33 24 V13 A10 10 0 0 1 53 13 V24 Z", VERT, VERT_FONCE, 2.2);
        SVGPath capsuleIvoire = chemin(
                "M33 24 H53 V37 A10 10 0 0 1 33 37 Z", IVOIRE, VERT_FONCE, 2.2);
        SVGPath anneau = chemin(
                "M31.8 21.7 H54.2 A2.3 2.3 0 0 1 54.2 26.3 H31.8 A2.3 2.3 0 0 1 31.8 21.7 Z",
                OR, OR_FONCE, 0.9);
        SVGPath comprime = chemin(
                "M7 39 A16 16 0 1 0 39 39 A16 16 0 1 0 7 39 Z", MENTHE, VERT_FONCE, 2.2);

        SVGPath score = new SVGPath();
        score.setContent("M9.2 39 H36.8");
        score.setFill(Color.TRANSPARENT);
        score.setStroke(VERT_FONCE);
        score.setStrokeWidth(1.8);
        score.setStrokeLineCap(StrokeLineCap.ROUND);

        dessin = new Group(capsuleVerte, capsuleIvoire, anneau, comprime, score);
        dessin.getTransforms().add(echelle);
        getChildren().add(dessin);
    }

    private static SVGPath chemin(String contenu, Color remplissage,
                                  Color contour, double epaisseur) {
        SVGPath chemin = new SVGPath();
        chemin.setContent(contenu);
        chemin.setFill(remplissage);
        chemin.setStroke(contour);
        chemin.setStrokeWidth(epaisseur);
        chemin.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return chemin;
    }

    @Override
    protected void layoutChildren() {
        double taille = Math.min(getWidth(), getHeight());
        double facteur = taille / VIEWBOX;
        echelle.setX(facteur);
        echelle.setY(facteur);

        Bounds limites = dessin.getLayoutBounds();
        dessin.setTranslateX((getWidth() - limites.getWidth() * facteur) / 2.0
                - limites.getMinX() * facteur);
        dessin.setTranslateY((getHeight() - limites.getHeight() * facteur) / 2.0
                - limites.getMinY() * facteur);
    }
}

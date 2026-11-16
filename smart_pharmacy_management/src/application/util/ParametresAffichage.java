package application.util;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tooltip;
import javafx.stage.Window;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

/**
 * Réglages d'affichage de l'application.
 *
 * Les tailles de police du CSS sont exprimées en {@code em} : il suffit donc de
 * changer la taille de base sur la racine de chaque scène pour agrandir ou
 * réduire l'ensemble de l'interface.
 */
public final class ParametresAffichage {

    public enum TailleTexte {
        PETIT("Petit", "taille-petit"),
        MOYEN("Moyen", "taille-moyen"),
        GRAND("Grand", "taille-grand");

        private final String libelle;
        private final String classeCss;

        TailleTexte(String libelle, String classeCss) {
            this.libelle = libelle;
            this.classeCss = classeCss;
        }

        public String getLibelle() {
            return libelle;
        }

        public String getClasseCss() {
            return classeCss;
        }
    }

    private static final String CLE_TAILLE = "tailleTexte";
    private static final TailleTexte[] VALEURS = TailleTexte.values();
    private static final List<String> CLASSES_TAILLE = List.of(
            TailleTexte.PETIT.classeCss,
            TailleTexte.MOYEN.classeCss,
            TailleTexte.GRAND.classeCss);

    private static final Preferences PREFERENCES = creerPreferences();

    private static final ObjectProperty<TailleTexte> TAILLE =
            new SimpleObjectProperty<>(charger());

    private static final List<WeakReference<ComboBox<TailleTexte>>> SELECTEURS =
            new ArrayList<>();

    static {
        TAILLE.addListener((obs, ancienne, nouvelle) -> {
            if (nouvelle == null) {
                return;
            }
            enregistrer(nouvelle);
            Platform.runLater(() -> {
                appliquerAToutesLesFenetres();
                synchroniserSelecteurs(nouvelle);
            });
        });
    }

    private ParametresAffichage() {}

    public static TailleTexte getTaille() {
        return TAILLE.get();
    }

    public static void definirTaille(TailleTexte taille) {
        if (taille != null) {
            TAILLE.set(taille);
        }
    }

    /** Applique la taille choisie à la racine d'une scène (ou d'une vue). */
    public static void appliquer(Parent racine) {
        if (racine == null) {
            return;
        }
        racine.getStyleClass().removeAll(CLASSES_TAILLE);
        racine.getStyleClass().add(getTaille().classeCss);
    }

    public static void appliquer(Scene scene) {
        if (scene != null) {
            appliquer(scene.getRoot());
        }
    }

    /** Met à jour immédiatement toutes les fenêtres ouvertes. */
    public static void appliquerAToutesLesFenetres() {
        for (Window fenetre : Window.getWindows()) {
            if (fenetre.getScene() != null) {
                appliquer(fenetre.getScene());
            }
        }
    }

    /** Configure une liste déroulante Petit / Moyen / Grand déjà créée en FXML. */
    public static void configurerSelecteur(ComboBox<TailleTexte> selecteur) {
        if (selecteur == null) {
            return;
        }
        selecteur.getItems().setAll(VALEURS);
        selecteur.setCellFactory(liste -> creerCellule());
        selecteur.setButtonCell(creerCellule());
        selecteur.setVisibleRowCount(VALEURS.length);
        selecteur.setTooltip(new Tooltip("Taille du texte de l'application"));
        selecteur.setValue(getTaille());
        selecteur.valueProperty().addListener((obs, ancienne, nouvelle) -> {
            if (nouvelle != null) {
                definirTaille(nouvelle);
            }
        });

        SELECTEURS.removeIf(reference -> reference.get() == null);
        SELECTEURS.add(new WeakReference<>(selecteur));
    }

    private static void synchroniserSelecteurs(TailleTexte taille) {
        SELECTEURS.removeIf(reference -> reference.get() == null);
        for (WeakReference<ComboBox<TailleTexte>> reference : SELECTEURS) {
            ComboBox<TailleTexte> selecteur = reference.get();
            if (selecteur != null && selecteur.getValue() != taille) {
                selecteur.setValue(taille);
            }
        }
    }

    private static ListCell<TailleTexte> creerCellule() {
        return new ListCell<>() {
            @Override
            protected void updateItem(TailleTexte taille, boolean vide) {
                super.updateItem(taille, vide);
                setText(vide || taille == null ? null : taille.getLibelle());
            }
        };
    }

    private static Preferences creerPreferences() {
        try {
            return Preferences.userNodeForPackage(ParametresAffichage.class);
        } catch (RuntimeException e) {
            Log.alerte("Préférences d'affichage indisponibles : " + e.getMessage());
            return null;
        }
    }

    private static TailleTexte charger() {
        if (PREFERENCES == null) {
            return TailleTexte.MOYEN;
        }
        try {
            return TailleTexte.valueOf(
                    PREFERENCES.get(CLE_TAILLE, TailleTexte.MOYEN.name()));
        } catch (RuntimeException e) {
            return TailleTexte.MOYEN;
        }
    }

    private static void enregistrer(TailleTexte taille) {
        if (PREFERENCES == null) {
            return;
        }
        try {
            PREFERENCES.put(CLE_TAILLE, taille.name());
        } catch (RuntimeException e) {
            Log.alerte("Impossible d'enregistrer la taille du texte : " + e.getMessage());
        }
    }
}

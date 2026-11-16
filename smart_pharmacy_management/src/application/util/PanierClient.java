package application.util;

import application.model.Reservation;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Panier du client connecté, partagé entre l'accueil public et l'espace client :
 * il survit quand le client change d'écran. Vidé à la déconnexion.
 */
public final class PanierClient {

    private static final ObservableList<Reservation> LIGNES = FXCollections.observableArrayList();

    private PanierClient() {}

    public static ObservableList<Reservation> lignes() {
        return LIGNES;
    }

    public static void vider() {
        LIGNES.clear();
    }
}
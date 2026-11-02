package application.util;

import application.model.Reservation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Coordonnées de la pharmacie, lues depuis dao.properties.
 * Pas de table dédiée en base : ce sont des informations d'exploitation
 * fixes, pas des données métier gérées par les pharmaciens.
 */
public final class PharmacyConfig {

    private static final String CONFIG_FILE = "/dao.properties";
    private static final String nom;
    private static final String adresse;
    private static final String telephone;

    static {
        Properties props = new Properties();
        try (InputStream in = PharmacyConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            // Pas bloquant : l'en-tête de facture restera vide plutôt que planter l'appli.
        }
        nom = props.getProperty("pharmacie.nom", "Tawfekh Pharmacie");
        adresse = props.getProperty("pharmacie.adresse", "");
        telephone = props.getProperty("pharmacie.telephone", "");
    }

    private PharmacyConfig() {}

    public static String getNom() { return nom; }
    public static String getAdresse() { return adresse; }
    public static String getTelephone() { return telephone; }
}
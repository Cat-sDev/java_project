package application.util;

import application.exception.DAOConfigException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String CONFIG_FILE = "/dao.properties";
    private static String url;
    private static String user;
    private static String password;

    // Bloc statique : exécuté une seule fois au premier chargement de la classe.
    // On lit la config et on enregistre le driver AVANT toute tentative de connexion.
    static {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new DAOConfigException(
                        "Fichier " + CONFIG_FILE + " introuvable dans le classpath.");
            }
            props.load(in);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");

            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException e) {
            throw new DAOConfigException("Erreur de lecture de dao.properties", e);
        } catch (ClassNotFoundException e) {
            throw new DAOConfigException(
                    "Driver MySQL introuvable — vérifie mysql-connector-j-9.7.0.jar dans le build path", e);
        }
    }

    private DatabaseConnection() {} // classe utilitaire : pas d'instance

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DAOConfigException("Connexion à la base impossible", e);
        }
    }
}
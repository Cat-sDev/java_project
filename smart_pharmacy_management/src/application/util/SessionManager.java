package application.util;

import application.model.Utilisateur;

public final class SessionManager {

    private static Utilisateur utilisateurConnecte;

    private SessionManager() {}

    public static void connecter(Utilisateur utilisateur) {
        utilisateurConnecte = utilisateur;
    }

    public static Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public static boolean estConnecte() {
        return utilisateurConnecte != null;
    }

    public static void deconnecter() {
        utilisateurConnecte = null;
    }
}
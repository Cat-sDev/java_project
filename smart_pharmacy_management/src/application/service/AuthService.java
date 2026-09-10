package application.service;

import application.dao.UtilisateurDAOImp;
import application.dao.impl.UtilisateurDAO;
import application.model.Utilisateur;
import application.util.PasswordUtil;
import application.util.SessionManager;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAOImp();

    // Retourne l'utilisateur connecté (avec son vrai rôle : Administrateur/Pharmacien/Client),
    // ou null si l'email est inconnu OU si le mot de passe est incorrect.
    public Utilisateur seConnecter(String email, String motDePasseClair) {
        Utilisateur utilisateur = utilisateurDAO.trouverParEmail(email);
        if (utilisateur == null) {
            return null;
        }
        boolean motDePasseValide = PasswordUtil.verifier(motDePasseClair, utilisateur.getMotDePasse());
        return motDePasseValide ? utilisateur : null;
    }
    public boolean estAdministrateur() {
        Utilisateur u = SessionManager.getUtilisateurConnecte();
        return u != null && "Administrateur".equals(u.getRole());
    }
}
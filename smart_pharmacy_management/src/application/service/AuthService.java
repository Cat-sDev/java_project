package application.service;

import application.dao.UtilisateurDAOImp;
import application.dao.impl.UtilisateurDAO;
import application.model.Utilisateur;
import application.util.AccessControl;
import application.util.PasswordUtil;
import application.util.Permission;
import application.util.SessionManager;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAOImp();

    public Utilisateur seConnecter(String email, String motDePasseClair) {
        Utilisateur utilisateur = utilisateurDAO.trouverParEmail(email);
        if (utilisateur == null) {
            return null;
        }
        boolean motDePasseValide = PasswordUtil.verifier(motDePasseClair, utilisateur.getMotDePasse());
        return motDePasseValide ? utilisateur : null;
    }

}
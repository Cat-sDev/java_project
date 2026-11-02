package application.service;

import application.dao.UtilisateurDAOImp;
import application.dao.impl.UtilisateurDAO;
import application.exception.DAOException;
import application.model.Client;
import application.model.Pharmacien;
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
        if (!motDePasseValide) {
            return null;
        }
        if (utilisateur instanceof Pharmacien pharmacien && pharmacien.isSuspendu()) {
            throw new DAOException("Votre compte pharmacien est suspendu. Contactez l'administrateur.");
        }
        if (utilisateur instanceof Client client && client.isSuspendu()) {
            throw new DAOException("Votre compte client est suspendu. Contactez l'administrateur.");
        }
        return utilisateur;
    }

}
package application.service;

import application.dao.UtilisateurDAO;
import application.dao.UtilisateurDAOImp;
import application.model.Utilisateur;
import application.util.PasswordUtil;
import application.util.SessionManager;

public class AuthService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAOImp();

    public Utilisateur connexion(String email, String motDePasseEnClair) throws Exception {
        if (email == null || email.isBlank() || motDePasseEnClair == null || motDePasseEnClair.isBlank()) {
            throw new Exception("Veuillez renseigner votre identifiant et votre mot de passe.");
        }

        String motDePasseHache = PasswordUtil.hacher(motDePasseEnClair);
        Utilisateur utilisateur = utilisateurDAO.authentifier(email, motDePasseHache);

        if (utilisateur == null) {
            throw new Exception("Identifiant ou mot de passe incorrect.");
        }

        SessionManager.ouvrirSession(utilisateur);
        return utilisateur;
    }

    public void deconnexion() {
        SessionManager.fermerSession();
    }

    public Utilisateur utilisateurConnecte() {
        return SessionManager.getUtilisateurConnecte();
    }

    public boolean estAdministrateur() {
        Utilisateur u = utilisateurConnecte();
        return u != null && Utilisateur.ROLE_ADMINISTRATEUR.equals(u.getRole());
    }
}
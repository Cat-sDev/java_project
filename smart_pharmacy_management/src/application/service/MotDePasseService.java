package application.service;

import application.dao.TokenReinitialisationDAOImp;
import application.dao.impl.TokenReinitialisationDAO;
import application.exception.DAOException;
import application.model.TokenReinitialisation;
import application.model.Utilisateur;
import application.util.EmailService;
import application.util.TokenUtil;

import java.time.LocalDateTime;

public class MotDePasseService {

    private final TokenReinitialisationDAO tokenDAO = new TokenReinitialisationDAOImp();
    private final UtilisateurService utilisateurService = new UtilisateurService();

    /**
     * Étape 1 : l'utilisateur demande une réinitialisation.
     * Vérifie que l'email existe, génère un token, le stocke haché, et l'envoie.
     */
    public boolean demanderReinitialisation(String email) {
        if (email == null || email.isBlank()) {
            throw new DAOException("L'adresse email est obligatoire.");
        }

        Utilisateur utilisateur = utilisateurService.trouverParEmailSansDroits(email.trim());
        if (utilisateur == null) {
            throw new DAOException("Aucun compte n'est associé à cette adresse email.");
        }

        String tokenClair = TokenUtil.genererToken();
        String tokenHache = TokenUtil.hacher(tokenClair);
        LocalDateTime expiration = LocalDateTime.now().plusMinutes(tokenDAO.getDureeValiditeMinutes());

        tokenDAO.creer(utilisateur.getIdUser(), tokenHache, expiration);

        EmailService.getInstance().envoyerReinitialisation(utilisateur.getEmail(), tokenClair);
        return true;
    }

    /**
     * Étape 2 : valide le token saisi par l'utilisateur.
     * Retourne le token correspondant s'il est valide (non expiré, non utilisé).
     */
    public TokenReinitialisation validerToken(String tokenClair) {
        if (tokenClair == null || tokenClair.isBlank()) {
            throw new DAOException("Le code de réinitialisation est obligatoire.");
        }

        String tokenHache = TokenUtil.hacher(tokenClair);
        TokenReinitialisation token = tokenDAO.trouverParTokenHache(tokenHache);

        if (token == null) {
            throw new DAOException("Code de réinitialisation invalide.");
        }
        if (!token.estValide()) {
            throw new DAOException("Code de réinitialisation expiré ou déjà utilisé.");
        }

        return token;
    }

    /**
     * Étape 3 : définit le nouveau mot de passe et invalide le token.
     */
    public void reinitialiser(String tokenClair, String nouveauMotDePasse) {
//        if (nouveauMotDePasse == null || nouveauMotDePasse.length() < 8) {
            if (nouveauMotDePasse == null || nouveauMotDePasse.length() < 2) {
            throw new DAOException("Le mot de passe doit contenir au moins 2 caractères.");
        }

        TokenReinitialisation token = validerToken(tokenClair);

        Utilisateur utilisateur = utilisateurService.trouverParIdSansDroits(token.getIdUtil());
        if (utilisateur == null) {
            throw new DAOException("Utilisateur introuvable.");
        }

        utilisateur.setMotDePasse(nouveauMotDePasse);
        utilisateurService.modifierMotDePasseSansDroits(utilisateur);

        tokenDAO.marquerUtilise(token.getIdToken());
    }
}

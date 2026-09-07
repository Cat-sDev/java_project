package application.service;

import application.dao.UtilisateurDAO;
import application.dao.UtilisateurDAOImp;
import application.model.Utilisateur;
import application.util.PasswordUtil;

import java.util.List;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAOImp();
    private final AuthService authService = new AuthService();

    public void creerCompteUtilisateur(Utilisateur utilisateur, String motDePasseEnClair, String numeroOrdreSiPharmacien) throws Exception {
        verifierDroitsAdministrateur();
        validerUtilisateur(utilisateur);

        utilisateur.setMotDePasse(PasswordUtil.hacher(motDePasseEnClair));
        utilisateurDAO.creerUtilisateur(utilisateur, numeroOrdreSiPharmacien);
    }

    public void modifierCompteUtilisateur(Utilisateur utilisateur) throws Exception {
        verifierDroitsAdministrateur();
        validerUtilisateur(utilisateur);
        utilisateurDAO.modifier(utilisateur);
    }

    public void supprimerCompteUtilisateur(int idUtil) throws Exception {
        verifierDroitsAdministrateur();
        utilisateurDAO.supprimer(idUtil);
    }

    public List<Utilisateur> listerTousLesComptes() throws Exception {
        verifierDroitsAdministrateur();
        return utilisateurDAO.listerTous();
    }

    public Utilisateur rechercherParId(int idUtil) throws Exception {
        return utilisateurDAO.rechercherParId(idUtil);
    }

    private void verifierDroitsAdministrateur() throws Exception {
        if (!authService.estAdministrateur()) {
            throw new Exception("Accès refusé : seul le DISI/administrateur peut gérer les comptes utilisateurs.");
        }
    }

    private void validerUtilisateur(Utilisateur utilisateur) throws Exception {
        if (utilisateur.getNom() == null || utilisateur.getNom().isBlank()) {
            throw new Exception("Le nom est obligatoire.");
        }
        if (utilisateur.getEmail() == null || utilisateur.getEmail().isBlank()) {
            throw new Exception("L'email est obligatoire.");
        }
        if (utilisateur.getRole() == null) {
            throw new Exception("Un rôle doit être attribué (ADMINISTRATEUR ou PHARMACIEN).");
        }
    }
}
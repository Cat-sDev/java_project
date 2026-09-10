package application.service;

import application.dao.PharmacienDAOImp;
import application.dao.UtilisateurDAOImp;
import application.dao.impl.PharmacienDAO;
import application.dao.impl.UtilisateurDAO;
import application.exception.DAOException;
import application.model.Pharmacien;
import application.model.Utilisateur;
import application.util.PasswordUtil;

import java.util.List;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAOImp();
    private final PharmacienDAO pharmacienDAO = new PharmacienDAOImp();
    private final AuthService authService = new AuthService();

    // Le DISI ne crée que des comptes pharmaciens (cahier des charges 4.1.1).
    public void creerComptePharmacien(Pharmacien pharmacien, String motDePasseEnClair) {
        verifierDroitsAdministrateur();
        validerUtilisateur(pharmacien);

        if (pharmacien.getNumeroOrdre() == null || pharmacien.getNumeroOrdre().isBlank()) {
            throw new DAOException("Le numéro d'ordre est obligatoire pour un pharmacien.");
        }

        pharmacien.setMotDePasse(PasswordUtil.hacher(motDePasseEnClair));
        pharmacienDAO.ajouter(pharmacien); // gère déjà UTILISATEUR + PHARMACIEN en transaction
    }

    public void modifierComptePharmacien(Pharmacien pharmacien) {
        verifierDroitsAdministrateur();
        validerUtilisateur(pharmacien);
        pharmacienDAO.modifier(pharmacien);
    }

    public void supprimerComptePharmacien(Integer idUtil) {
        verifierDroitsAdministrateur();
        pharmacienDAO.supprimer(idUtil);
    }

    public List<Utilisateur> listerTousLesComptes() {
        verifierDroitsAdministrateur();
        return utilisateurDAO.trouverTous();
    }

    public Utilisateur trouverParId(Integer idUtil) {
        verifierDroitsAdministrateur();
        return utilisateurDAO.trouverParId(idUtil);
    }

    private void verifierDroitsAdministrateur() {
        if (!authService.estAdministrateur()) {
            throw new DAOException("Accès refusé : seul le DISI/administrateur peut gérer les comptes utilisateurs.");
        }
    }

    private void validerUtilisateur(Utilisateur utilisateur) {
        if (utilisateur.getNom() == null || utilisateur.getNom().isBlank()) {
            throw new DAOException("Le nom est obligatoire.");
        }
        if (utilisateur.getEmail() == null || utilisateur.getEmail().isBlank()) {
            throw new DAOException("L'email est obligatoire.");
        }
    }
}
package application.service;

import application.dao.AdministrateurDAOImp;
import application.dao.PharmacienDAOImp;
import application.dao.UtilisateurDAOImp;
import application.dao.impl.AdministrateurDAO;
import application.dao.impl.PharmacienDAO;
import application.dao.impl.UtilisateurDAO;
import application.exception.DAOException;
import application.model.Administrateur;
import application.model.Pharmacien;
import application.model.Utilisateur;
import application.util.AccessControl;
import application.util.PasswordUtil;
import application.util.Permission;
import application.util.SessionManager;

import java.util.List;

public class UtilisateurService {

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAOImp();
    private final PharmacienDAO pharmacienDAO = new PharmacienDAOImp();
    private final AuthService authService = new AuthService();
    private final AdministrateurDAO administrateurDAO = new AdministrateurDAOImp();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();


    private String genererEmailUnique(String nom) {
        String base = nom.toLowerCase().replaceAll("[^a-z]", ""); // retire espaces/accents/tirets
        java.util.Random random = new java.util.Random();
        String email;
        do {
            int nombre = random.nextInt(100); // 0 à 99 -> "5" ou "54", jamais de zéro devant
            email = base + nombre + "@pharmacie.sn";
        } while (utilisateurDAO.trouverParEmail(email) != null);
        return email;
    }

    public String creerComptePharmacien(Pharmacien pharmacien, String motDePasseClair) {
        verifierDroitsAdministrateur();

        if (pharmacien.getNom() == null || pharmacien.getNom().isBlank()) {
            throw new DAOException("Le nom est obligatoire.");
        }
        if (pharmacien.getNumeroOrdre() == null || pharmacien.getNumeroOrdre().isBlank()) {
            throw new DAOException("Le numéro d'ordre du pharmacien est obligatoire.");
        }
        if (motDePasseClair == null || motDePasseClair.isBlank()) {
            throw new DAOException("Le mot de passe est obligatoire.");
        }

        String email = genererEmailUnique(pharmacien.getNom());
        pharmacien.setEmail(email);
        pharmacien.setMotDePasse(motDePasseClair);

        pharmacienDAO.ajouter(pharmacien);
        journalActiviteService.enregistrer("Compte pharmacien créé : " + pharmacien.getPrenom() + " " + pharmacien.getNom());
        return email;
    }
    public void modifierComptePharmacien(Pharmacien pharmacien) {
        verifierDroitsAdministrateur();
        validerUtilisateur(pharmacien);
        pharmacienDAO.modifier(pharmacien);
        journalActiviteService.enregistrer("Compte pharmacien modifié : " + pharmacien.getPrenom() + " " + pharmacien.getNom());
    }

    public void modifierSuspensionPharmacien(Integer idUtil, boolean suspendu) {
        verifierDroitsAdministrateur();
        Pharmacien pharmacien = pharmacienDAO.trouverParId(idUtil);
        if (pharmacien == null) {
            throw new DAOException("Pharmacien introuvable.");
        }
        pharmacienDAO.modifierSuspension(idUtil, suspendu);
        journalActiviteService.enregistrer("Compte pharmacien " + (suspendu ? "suspendu" : "réactivé")
                + " : " + pharmacien.getPrenom() + " " + pharmacien.getNom());
    }

    public List<Utilisateur> listerTousLesComptes() {
        verifierDroitsAdministrateur();
        return utilisateurDAO.trouverTous();
    }

    public Utilisateur trouverParId(Integer idUtil) {
        verifierDroitsAdministrateur();
        return utilisateurDAO.trouverParId(idUtil);
    }

    public Utilisateur trouverParEmailSansDroits(String email) {
        return utilisateurDAO.trouverParEmail(email);
    }

    public Utilisateur trouverParIdSansDroits(Integer idUtil) {
        return utilisateurDAO.trouverParId(idUtil);
    }

    public void modifierMotDePasseSansDroits(Utilisateur utilisateur) {
        if (utilisateur.getIdUser() == null) {
            throw new DAOException("Identifiant utilisateur manquant.");
        }
        utilisateurDAO.mettreAJourMotDePasse(
                utilisateur.getIdUser(),
                PasswordUtil.hacher(utilisateur.getMotDePasse()));
    }

    private void verifierDroitsAdministrateur() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_UTILISATEURS);
    }

    private void validerUtilisateur(Utilisateur utilisateur) {
        if (utilisateur.getNom() == null || utilisateur.getNom().isBlank()) {
            throw new DAOException("Le nom est obligatoire.");
        }
        if (utilisateur.getEmail() == null || utilisateur.getEmail().isBlank()) {
            throw new DAOException("L'email est obligatoire.");
        }
    }

    public List<Pharmacien> listerPharmaciens() {
        verifierDroitsAdministrateur();
        return pharmacienDAO.trouverTous();
    }

    public List<Administrateur> listerAdministrateurs() {
        verifierDroitsAdministrateur();
        return administrateurDAO.trouverTous();
    }
}
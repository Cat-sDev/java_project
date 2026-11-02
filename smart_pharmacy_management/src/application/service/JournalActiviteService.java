package application.service;

import application.dao.JournalActiviteDAOImp;
import application.dao.impl.JournalActiviteDAO;
import application.exception.DAOException;
import application.model.JournalEntree;
import application.model.Utilisateur;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.util.List;

public class JournalActiviteService {

    private final JournalActiviteDAO journalDAO = new JournalActiviteDAOImp();

    /**
     * Trace une action de l'utilisateur actuellement connecté. Aucune session
     * (ex. inscription d'un client, lancement de l'application) => rien à
     * tracer, on repart silencieusement.
     *
     * L'échec d'écriture est avalé : le journal est un effet de bord, une
     * panne de journalisation ne doit jamais bloquer la vente qui a réussi,
     * ni faire croire à son échec.
     */
    public void enregistrer(String action) {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        if (connecte == null || connecte.getIdUser() == null) {
            return;
        }
        try {
            journalDAO.enregistrer(connecte.getIdUser(), action);
        } catch (DAOException ignore) {
            // effet de bord non bloquant : voir commentaire de classe
        }
    }

    /**
     * Lecture réservée à la supervision (rôle Administrateur/DISI). Défense
     * en profondeur : ne dépend jamais du filtre d'UI du sidebar.
     */
    public List<JournalEntree> lister(int limite) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.SUPERVISER_SYSTEME);
        return journalDAO.lister(limite);
    }

    /**
     * Activité d'un utilisateur précis, pour la fiche client de l'administrateur.
     */
    public List<JournalEntree> listerParUtilisateur(Integer idUtilisateur, int limite) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.SUPERVISER_SYSTEME);
        return journalDAO.listerParUtilisateur(idUtilisateur, limite);
    }
}
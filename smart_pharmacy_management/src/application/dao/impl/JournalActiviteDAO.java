package application.dao.impl;

import application.model.JournalEntree;

import java.util.List;

public interface JournalActiviteDAO {

    /**
     * Ajoute une entrée au journal pour l'utilisateur donné.
     */
    void enregistrer(Integer idUtilisateur, String action);

    /**
     * Retourne les derniers événements, du plus récent au plus ancien.
     */
    List<JournalEntree> lister(int limite);

    /**
     * Retourne les derniers événements d'un utilisateur donné.
     */
    List<JournalEntree> listerParUtilisateur(Integer idUtilisateur, int limite);
}
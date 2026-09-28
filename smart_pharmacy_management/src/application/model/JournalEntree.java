package application.model;

import java.time.LocalDateTime;

/**
 * Une entrée du journal d'activité (table JOURNALACTIVITE, CDC 3.1).
 * L'utilisateur est affiché sous la forme « Prenom Nom » fournie par la
 * jointure sur UTILISATEUR : le journal ne conserve que son identifiant.
 */
public class JournalEntree {

    private final Integer idJournal;
    private final String utilisateur;
    private final String action;
    private final LocalDateTime dateHeure;

    public JournalEntree(Integer idJournal, String utilisateur, String action, LocalDateTime dateHeure) {
        this.idJournal = idJournal;
        this.utilisateur = utilisateur;
        this.action = action;
        this.dateHeure = dateHeure;
    }

    public Integer getIdJournal() { return idJournal; }
    public String getUtilisateur() { return utilisateur; }
    public String getAction() { return action; }
    public LocalDateTime getDateHeure() { return dateHeure; }

    @Override
    public String toString() {
        return "JournalEntree{" + idJournal + ", " + utilisateur + " : " + action + " @ " + dateHeure + "}";
    }
}
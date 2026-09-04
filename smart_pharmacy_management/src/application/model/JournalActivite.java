package application.model;

import java.util.Date;

public class JournalActivite {
    private Integer idJournalActivite;
    private Utilisateur utilisateur;
    private String action;
    private Date dateHeureActivite;

    public JournalActivite() {}

    public JournalActivite(Integer idJournalActivite, Utilisateur utilisateur, String action, Date dateHeureActivite) {
        this.idJournalActivite = idJournalActivite;
        this.utilisateur = utilisateur;
        this.action = action;
        this.dateHeureActivite = dateHeureActivite;
    }

    public Integer getIdJournalActivite() {
        return idJournalActivite;
    }
    public void setIdJournalActivite(Integer idJournalActivite) {
        this.idJournalActivite = idJournalActivite;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getAction() {
        return action;
    }
    public void setAction(String action) {
        this.action = action;
    }

    public Date getDateHeureActivite() {
        return dateHeureActivite;
    }
    public void setDateHeureActivite(Date dateHeureActivite) {
        this.dateHeureActivite = dateHeureActivite;
    }
}

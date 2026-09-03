package application.model;

public class JournalActivite {
    private String idJournalActivite;
    private Utilisateur utilisateur;
    private String action;
    private String dateHeureActivite;

    public JournalActivite() {}

    public JournalActivite(String idJournalActivite, Utilisateur utilisateur, String action, String dateHeureActivite) {
        this.idJournalActivite = idJournalActivite;
        this.utilisateur = utilisateur;
        this.action = action;
        this.dateHeureActivite = dateHeureActivite;
    }

    public String getIdJournalActivite() {
        return idJournalActivite;
    }
    public void setIdJournalActivite(String idJournalActivite) {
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

    public String getDateHeureActivite() {
        return dateHeureActivite;
    }
    public void setDateHeureActivite(String dateHeureActivite) {
        this.dateHeureActivite = dateHeureActivite;
    }
}

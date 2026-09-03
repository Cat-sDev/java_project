package application.model;

public class JournalActivite {
    private int idJournalActivite;
    private Utilisateur utilisateur;
    private String action;
    private String dateHeureActivite;

    public JournalActivite() {}

    public JournalActivite(int idJournalActivite, Utilisateur utilisateur, String action, String dateHeureActivite) {
        this.idJournalActivite = idJournalActivite;
        this.utilisateur = utilisateur;
        this.action = action;
        this.dateHeureActivite = dateHeureActivite;
    }

    public int getIdJournalActivite() {
        return idJournalActivite;
    }
    public void setIdJournalActivite(int idJournalActivite) {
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

package application.model;

import java.sql.Timestamp;

public class JournalActivite {

    private int idJournal;
    private int idUtil;
    private String action;
    private Timestamp dateHeure;

    public JournalActivite() {
    }

    public JournalActivite(int idUtil, String action) {
        this.idUtil = idUtil;
        this.action = action;
        this.dateHeure = new Timestamp(System.currentTimeMillis());
    }

    public int getIdJournal() { return idJournal; }
    public void setIdJournal(int idJournal) { this.idJournal = idJournal; }
    public int getIdUtil() { return idUtil; }
    public void setIdUtil(int idUtil) { this.idUtil = idUtil; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public Timestamp getDateHeure() { return dateHeure; }
    public void setDateHeure(Timestamp dateHeure) { this.dateHeure = dateHeure; }
}
package application.model;

import java.sql.Timestamp;

public class Administrateur extends Utilisateur {

    private Timestamp dateDerniereSupervision;

    @Override
    public String getRole() {
        return "Administrateur";
    }

    public Timestamp getDateDerniereSupervision() { return dateDerniereSupervision; }
    public void setDateDerniereSupervision(Timestamp dateDerniereSupervision) {
        this.dateDerniereSupervision = dateDerniereSupervision;
    }
}
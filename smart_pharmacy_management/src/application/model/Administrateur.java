package application.model;

import java.sql.Timestamp;

public class Administrateur extends Utilisateur {

    private static final String ROLE_ADMINISTRATEUR = null;
	private Timestamp dateDerniereSupervision;

    public Administrateur() {
        setRole(ROLE_ADMINISTRATEUR);
    }

    public Timestamp getDateDerniereSupervision() { return dateDerniereSupervision; }
    public void setDateDerniereSupervision(Timestamp dateDerniereSupervision) { this.dateDerniereSupervision = dateDerniereSupervision; }
}
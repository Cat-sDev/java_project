package application.model;

import java.sql.Date;

public class Pharmacien extends Utilisateur {
    private Integer idPharmacien;
    private String numeroOrdre;
    private Date dateDEmbauche;
    private boolean suspendu;


    public Pharmacien() {}

    @Override
    public String getRole() {
        return "Pharmacien";
    }

    public Pharmacien(String numeroOrdre, Date dateDEmbauche, int idUser) {
        this.numeroOrdre = numeroOrdre;
        this.dateDEmbauche = dateDEmbauche;
        this.idPharmacien = idUser;
    }

    public Integer getIdPharmacien() {
        return idPharmacien;
    }
    public void setIdPharmacien(Integer idPharmacien) {
        this.idPharmacien = idPharmacien;
    }

    public String getNumeroOrdre() {
        return numeroOrdre;
    }
    public void setNumeroOrdre(String numeroOrdre) {
        this.numeroOrdre = numeroOrdre;
    }

    public Date getDateDEmbauche() {
        return dateDEmbauche;
    }
    public void setDateDEmbauche (Date dateDEmbauche) {
        this.dateDEmbauche = dateDEmbauche;
    }

    public boolean isSuspendu() {
        return suspendu;
    }

    public void setSuspendu(boolean suspendu) {
        this.suspendu = suspendu;
    }
}
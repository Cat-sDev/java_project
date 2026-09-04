package application.model;

import java.util.Date;

public class Pharmacien extends Utilisateur {

    public Pharmacien() {}

    private String numeroOrdre;
    private Date dateDEmbauche;

    @Override
    public String getRole(){
        return "Pharmacien";
    }

    public String getNumeroOrdre(){
        return numeroOrdre;
    }
    public void setNumeroOrdre(String numeroOrdre){
        this.numeroOrdre = numeroOrdre;
    }

    public void setDateDEmbauche(Date dateDEmbauche){
        this.dateDEmbauche = dateDEmbauche;
    }
    public Date getDateDEmbauche(){
        return dateDEmbauche;
    }

}
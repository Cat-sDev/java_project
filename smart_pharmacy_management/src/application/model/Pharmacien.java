package application.model;

public class Pharmacien extends Utilisateur {

    public Pharmacien() {}

    private String numeroOrdre;
    private String dateDEmbauche;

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

    public void setDateDEmbauche(String dateDEmbauche){
        this.dateDEmbauche = dateDEmbauche;
    }
    public String getDateDEmbauche(){
        return dateDEmbauche;
    }

}
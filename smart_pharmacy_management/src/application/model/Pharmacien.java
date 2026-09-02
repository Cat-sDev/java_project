package application.model;

public class Pharmacien  extends Utilisateur{

    private String numeroOrdre;
    private String dateDEmbauche;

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
        this.dateDEmbauche = this.dateDEmbauche;
    }
    public String getDateDEmbauche(){
        return dateDEmbauche;
    }

}
package application.model;

public class Categorie {


    private String idCategorie;
    private String nomCategorie;

    public Categorie() {}
    public Categorie(String idCategorie, String nomCategorie) {
        this.idCategorie = idCategorie;
        this.nomCategorie = nomCategorie;
    }

    public String getIdCategorie() {
        return idCategorie;
    }
    public void setIdCategorie(String idCategorie) {
        this.idCategorie = idCategorie;
    }

    public String getNomCategorie() {
        return nomCategorie;
    }
    public void setNomCategorie(String nomCategorie) {
        this.nomCategorie = nomCategorie;
    }
}
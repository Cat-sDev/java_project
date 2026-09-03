package application.model;

public abstract class Utilisateur {
    private String idUser;
    private String prenom;
    private String nom;
    private String motDePasse;
    private String email;
    private String telephone;



    public Utilisateur() {}

    public Utilisateur (String idUser, String prenom, String nom, String motDePasse, String email, String telephone){
        this.idUser = idUser;
        this.prenom = prenom;
        this.nom = nom;
        this.motDePasse = motDePasse;
        this.email = email;
        this.telephone = telephone;
    }

    public abstract String getRole();

    public  String getIdUser() {
        return idUser;
    }
    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public String getPrenom() {
        return prenom;
    }
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getMotDePasse() {
        return motDePasse;
    }
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }


}


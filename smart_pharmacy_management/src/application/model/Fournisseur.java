package application.model;

public class Fournisseur {

    private Integer idFournisseur;
    private String nomEntrepriseFournisseur;
    private String nomResponsableFournisseur;
    private String telephoneFournisseur;
    private String emailFournisseur;
    private String adresseFournisseur;

    public Fournisseur() {}

    public Fournisseur(Integer idFournisseur, String nomEntrepriseFournisseur, String nomResponsableFournisseur, String telephoneFournisseur, String emailFournisseur, String adresseFournisseur) {
        this.idFournisseur = idFournisseur;
        this.nomEntrepriseFournisseur = nomEntrepriseFournisseur;
        this.nomResponsableFournisseur = nomResponsableFournisseur;
        this.telephoneFournisseur = telephoneFournisseur;
        this.emailFournisseur = emailFournisseur;
        this.adresseFournisseur = adresseFournisseur;
    }

    public Integer getIdFournisseur() {
        return idFournisseur;
    }
    public void setIdFournisseur(Integer idFournisseur) {
        this.idFournisseur = idFournisseur;
    }

    public String getNomEntrepriseFournisseur() {
        return nomEntrepriseFournisseur;
    }
    public void setNomEntrepriseFournisseur(String nomEntrepriseFournisseur) {
        this.nomEntrepriseFournisseur = nomEntrepriseFournisseur;
    }

    public String getNomResponsableFournisseur() {
        return nomResponsableFournisseur;
    }
    public void setNomResponsableFournisseur(String nomResponsableFournisseur) {
        this.nomResponsableFournisseur = nomResponsableFournisseur;
    }

    public String getTelephoneFournisseur() {
        return telephoneFournisseur;
    }
    public void setTelephoneFournisseur(String telephoneFournisseur) {
        this.telephoneFournisseur = telephoneFournisseur;
    }

    public String getEmailFournisseur() {
        return emailFournisseur;
    }
    public void setEmailFournisseur(String emailFournisseur) {
        this.emailFournisseur = emailFournisseur;
    }

    public String getAdresseFournisseur() {
        return adresseFournisseur;
    }
    public void setAdresseFournisseur(String adresseFournisseur) {
        this.adresseFournisseur = adresseFournisseur;
    }

    @Override
    public String toString() {
        return nomEntrepriseFournisseur;
    }
}

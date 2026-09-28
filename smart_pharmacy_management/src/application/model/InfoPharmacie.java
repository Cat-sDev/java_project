package application.model;

public class InfoPharmacie {

    private String nomPharmacie;
    private String adresse;
    private String telephone;

    public InfoPharmacie() {
    }

    public InfoPharmacie(String nomPharmacie, String adresse, String telephone) {
        this.nomPharmacie = nomPharmacie;
        this.adresse = adresse;
        this.telephone = telephone;
    }

    public String getNomPharmacie() { return nomPharmacie; }
    public void setNomPharmacie(String nomPharmacie) { this.nomPharmacie = nomPharmacie; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
}
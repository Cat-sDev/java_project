package application.model;

public class Client extends Utilisateur {

    private Integer idClient;
    private String adresse;

    public Client() {}

    @Override
    public String getRole(){
        return "Client";
    }

    public Integer getIdClient() {
        return idClient;
    }
    public void setIdClient(Integer idClient) {
        this.idClient = idClient;
    }

    public String getAdresse(){
        return adresse;
    }
    public void setAdresse(String adresse){
        this.adresse = adresse;
    }
}

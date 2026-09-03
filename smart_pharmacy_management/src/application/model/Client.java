package application.model;

public class Client extends Utilisateur {

    private String idClient;
    private String adresse;


    public Client() {}

    @Override
    public String getRole(){
        return "Client";
    }

    public String getIdClient() {
        return idClient;
    }
    public void setIdClient(String idClient) {
        this.idClient = idClient;
    }

    public String getAdresse(){
        return adresse;
    }
    public void setAdresse(String adresse){
        this.adresse = adresse;
    }
}
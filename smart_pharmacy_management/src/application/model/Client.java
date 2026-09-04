package application.model;

public class Client extends Utilisateur {

    private int idClient;
    private String adresse;


    public Client() {}

    @Override
    public String getRole(){
        return "Client";
    }

    public int getIdClient() {
        return idClient;
    }
    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getAdresse(){
        return adresse;
    }
    public void setAdresse(String adresse){
        this.adresse = adresse;
    }
}
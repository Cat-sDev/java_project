package application.model;

public class Vente {
    private String idVente;
    private Client client;
    private String dateVente;
    private double montantTotalVente;

    public Vente (String idVente, Client client, String dateVente, double montantTotalVente) {
        this.idVente = idVente;
        this.client = client;
        this.dateVente = dateVente;
        this.montantTotalVente = montantTotalVente;
    }

    public Vente (Client client, String dateVente, double montantTotalVente) {
        this.client = client;
        this.dateVente = dateVente;
        this.montantTotalVente = montantTotalVente;
    }

    public String getIdVente() {
        return idVente;
    }
    public void setIdVente(String idVente) {
        this.idVente = idVente;
    }

    public Client getClient() {
        return client;
    }
    public void setClient(Client client) {
        this.client = client;
    }

    public String getDateVente() {
        return dateVente;
    }
    public void setDateVente(String dateVente) {
        this.dateVente = dateVente;
    }

    public double getMontantTotalVente() {
        return montantTotalVente;
    }
    public void setMontantTotalVente(double montantTotalVente) {
        this.montantTotalVente = montantTotalVente;
    }


}
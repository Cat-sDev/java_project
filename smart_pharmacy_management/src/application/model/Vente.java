package application.model;

import java.util.Date;

public class Vente {
    private int idVente;
    private Client client;
    private Date dateVente;
    private double montantTotalVente;

    public Vente (int idVente, Client client, Date dateVente, double montantTotalVente) {
        this.idVente = idVente;
        this.client = client;
        this.dateVente = dateVente;
        this.montantTotalVente = montantTotalVente;
    }

    public Vente (Client client, Date dateVente, double montantTotalVente) {
        this.client = client;
        this.dateVente = dateVente;
        this.montantTotalVente = montantTotalVente;
    }

    public int getIdVente() {
        return idVente;
    }
    public void setIdVente(int idVente) {
        this.idVente = idVente;
    }

    public Client getClient() {
        return client;
    }
    public void setClient(Client client) {
        this.client = client;
    }

    public Date getDateVente() {
        return dateVente;
    }
    public void setDateVente(Date dateVente) {
        this.dateVente = dateVente;
    }

    public double getMontantTotalVente() {
        return montantTotalVente;
    }
    public void setMontantTotalVente(double montantTotalVente) {
        this.montantTotalVente = montantTotalVente;
    }


}
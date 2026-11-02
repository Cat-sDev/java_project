package application.model;

import java.util.Date;

public class Vente {
    private Integer idVente;
    private Client client;
    private Pharmacien pharmacien;
    private Date dateVente;
    private double montantTotalVente;
    private boolean issueCommande;

    public Vente() {}

    public Vente(Integer idVente, Client client, Date dateVente, double montantTotalVente) {
        this.idVente = idVente;
        this.client = client;
        this.dateVente = dateVente;
        this.montantTotalVente = montantTotalVente;
    }

    public Vente(Client client, Date dateVente, double montantTotalVente) {
        this.client = client;
        this.dateVente = dateVente;
        this.montantTotalVente = montantTotalVente;
    }

    public Integer getIdVente() { return idVente; }
    public void setIdVente(Integer idVente) { this.idVente = idVente; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Pharmacien getPharmacien() { return pharmacien; }
    public void setPharmacien(Pharmacien pharmacien) { this.pharmacien = pharmacien; }
    public Date getDateVente() { return dateVente; }
    public void setDateVente(Date dateVente) { this.dateVente = dateVente; }
    public double getMontantTotalVente() { return montantTotalVente; }
    public void setMontantTotalVente(double montantTotalVente) { this.montantTotalVente = montantTotalVente; }
    public boolean isIssueCommande() { return issueCommande; }
    public void setIssueCommande(boolean issueCommande) { this.issueCommande = issueCommande; }
    public String getOrigineAffichee() { return issueCommande ? "Commande" : "Comptoir"; }
}
package application.model;

import java.util.Date;

public class Facture {
    private Integer idFacture;
    private Vente vente;
    private String numeroFacture;
    private Date dateFacture;
    private double montantTotal;

    public Facture() {}

    public Facture(Integer idFacture, String numeroFacture, Date dateFacture, double montantTotal, Vente vente) {
        this.idFacture = idFacture;
        this.numeroFacture = numeroFacture;
        this.dateFacture = dateFacture;
        this.montantTotal = montantTotal;
        this.vente = vente;
    }

    public Integer getIdFacture() {
        return idFacture;
    }
    public void setIdFacture(Integer idFacture) {
        this.idFacture = idFacture;
    }

    public String getNumeroFacture() {
        return numeroFacture;
    }
    public void setNumeroFacture(String numeroFacture) {
        this.numeroFacture = numeroFacture;
    }

    public Date getDateFacture() {
        return dateFacture;
    }
    public void setDateFacture(Date dateFacture) {
        this.dateFacture = dateFacture;
    }

    public double getMontantTotal() {
        return montantTotal;
    }
    public void setMontantTotal(double montantTotal) {
        this.montantTotal = montantTotal;
    }

    public Vente getVente() {
        return vente;
    }
    public void setVente(Vente vente) {
        this.vente = vente;
    }

}

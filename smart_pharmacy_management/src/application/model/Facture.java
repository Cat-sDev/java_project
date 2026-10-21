package application.model;

import java.sql.Timestamp;

public class Facture {

    private Integer idFacture;
    private Integer idVente;
    private String numero;
    private Timestamp dateFacture;
    private double montantTotal;
    private boolean editee;
    private Timestamp dateEdition;

    public Facture() {}

    public Facture(Integer idVente, String numero, Timestamp dateFacture, double montantTotal) {
        this.idVente = idVente;
        this.numero = numero;
        this.dateFacture = dateFacture;
        this.montantTotal = montantTotal;
    }

    public Integer getIdFacture() { return idFacture; }
    public void setIdFacture(Integer idFacture) { this.idFacture = idFacture; }
    public Integer getIdVente() { return idVente; }
    public void setIdVente(Integer idVente) { this.idVente = idVente; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Timestamp getDateFacture() { return dateFacture; }
    public void setDateFacture(Timestamp dateFacture) { this.dateFacture = dateFacture; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
    public boolean isEditee() { return editee; }
    public void setEditee(boolean editee) { this.editee = editee; }
    public Timestamp getDateEdition() { return dateEdition; }
    public void setDateEdition(Timestamp dateEdition) { this.dateEdition = dateEdition; }

    @Override
    public String toString() {
        return "Facture{numero='" + numero + "', montantTotal=" + montantTotal + "}";
    }
}
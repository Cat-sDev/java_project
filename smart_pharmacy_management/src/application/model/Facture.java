package application.model;

public class Facture {
    private String idFacture;
    private  Vente vente;
    private String numeroFacture;
    private String dateFacture;
    private double MontantTotal;

    public Facture() {}

    public Facture (String idFacture, String numeroFacture, String dateFacture, double MontantTotal, Vente vente) {
        this.idFacture = idFacture;
        this.numeroFacture = numeroFacture;
        this.dateFacture = dateFacture;
        this.MontantTotal = MontantTotal;
        this.vente = vente;
    }

    public String getIdFacture() {
        return idFacture;
    }
    public void setIdFacture(String idFacture) {
        this.idFacture = idFacture;
    }

    public String getNumeroFacture() {
        return numeroFacture;
    }
    public void setNumeroFacture(String numeroFacture) {
        this.numeroFacture = numeroFacture;
    }

    public String getDateFacture() {
        return dateFacture;
    }
    public void setDateFacture(String dateFacture) {
        this.dateFacture = dateFacture;
    }

    public double getMontantTotal() {
        return MontantTotal;
    }
    public void setMontantTotal(double MontantTotal) {
        this.MontantTotal = MontantTotal;
    }

    public Vente getVente() {
        return vente;
    }
    public void setVente(Vente vente) {
        this.vente = vente;
    }


}

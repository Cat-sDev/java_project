package application.model;

public class DetailVente {
    private Integer idDetailVente;
    private int quantiteDetailVente;
    private double prixUnitaire;
    private double montantDetailVente;
    private Medicament medicament;
    private Vente vente;

    public DetailVente(){}

    public DetailVente(Integer idDetailVente, int quantiteDetailVente, double prixUnitaire, double montantDetailVente, Vente vente, Medicament medicament) {
        this.idDetailVente = idDetailVente;
        this.quantiteDetailVente = quantiteDetailVente;
        this.prixUnitaire = prixUnitaire;
        this.montantDetailVente = montantDetailVente;
        this.vente = vente;
        this.medicament = medicament;
    }

    public Integer getIdDetailVente() {
        return idDetailVente;
    }
    public void setIdDetailVente(Integer idDetailVente) {
        this.idDetailVente = idDetailVente;
    }

    public int getQuantiteDetailVente() {
        return quantiteDetailVente;
    }
    public void setQuantiteDetailVente(int quantiteDetailVente) {
        this.quantiteDetailVente = quantiteDetailVente;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }
    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public double getMontantDetailVente() {
        return montantDetailVente;
    }
    public void setMontantDetailVente(double montantDetailVente) {
        this.montantDetailVente = montantDetailVente;
    }

    public Medicament getMedicament() {
        return medicament;
    }
    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public Vente getVente() {
        return vente;
    }
    public void setVente(Vente vente) {
        this.vente = vente;
    }

}

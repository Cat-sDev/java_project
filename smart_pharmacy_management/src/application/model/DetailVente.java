package application.model;

public class DetailVente {
    private  int idDetailVente;
    private int quantiteDetailVente;
    private double prixUnitaire;
    private double montantDetailVente;
    private Medicament medicaments;
    private Vente vente;

    public DetailVente(){}

    public DetailVente (int idDetailVente, int quantiteDetailVente, double prixUnitaire, double montantDetailVente, Vente vente,  Medicament medicaments) {
        this.idDetailVente = idDetailVente;
        this.quantiteDetailVente = quantiteDetailVente;
        this.prixUnitaire = prixUnitaire;
        this.montantDetailVente = montantDetailVente;
        this.vente = vente;
        this.medicaments = medicaments;
    }

    public int getIdDetailVente() {
        return idDetailVente;
    }
    public void setIdDetailVente(int idDetailVente) {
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

    public Medicament getMedicaments() {
        return medicaments;
    }
    public void setMedicaments(Medicament medicaments) {
        this.medicaments = medicaments;
    }

    public Vente getVente() {
        return vente;
    }
    public void setVente(Vente vente) {
        this.vente = vente;
    }

}

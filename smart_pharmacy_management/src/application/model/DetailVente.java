package application.model;

public class DetailVente {

    private Integer idDetailVente;
    private Medicament medicament;
    private Vente vente;
    private int quantiteDetailVente;
    private double prixUnitaire;
    private double montantDetailVente;
    private boolean ordonnanceVerifiee = false;
    private Reservation reservationOrigine;

    public DetailVente() {}

    public DetailVente(Medicament medicament, int quantiteDetailVente, double prixUnitaire) {
        this.medicament = medicament;
        this.quantiteDetailVente = quantiteDetailVente;
        this.prixUnitaire = prixUnitaire;
        this.montantDetailVente = quantiteDetailVente * prixUnitaire;
    }

    public Integer getIdDetailVente() { return idDetailVente; }
    public void setIdDetailVente(Integer idDetailVente) { this.idDetailVente = idDetailVente; }

    public Medicament getMedicament() { return medicament; }
    public void setMedicament(Medicament medicament) { this.medicament = medicament; }

    public Vente getVente() { return vente; }
    public void setVente(Vente vente) { this.vente = vente; }

    public int getQuantiteDetailVente() { return quantiteDetailVente; }
    public void setQuantiteDetailVente(int quantiteDetailVente) {
        this.quantiteDetailVente = quantiteDetailVente;
        this.montantDetailVente = quantiteDetailVente * prixUnitaire;
    }

    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
        this.montantDetailVente = quantiteDetailVente * prixUnitaire;
    }

    public double getMontantDetailVente() { return montantDetailVente; }
    public void setMontantDetailVente(double montantDetailVente) { this.montantDetailVente = montantDetailVente; }

    public boolean isOrdonnanceVerifiee() { return ordonnanceVerifiee; }
    public void setOrdonnanceVerifiee(boolean ordonnanceVerifiee) { this.ordonnanceVerifiee = ordonnanceVerifiee; }

    public void verifierCoherenceMontant() {
        double montantMaximal = quantiteDetailVente * prixUnitaire;
        if (montantDetailVente > montantMaximal + 0.01) {
            throw new IllegalStateException(
                    "Incohérence détectée : le montant (" + montantDetailVente +
                            ") dépasse quantité × prix unitaire (" + montantMaximal + ").");
        }
    }

    public Reservation getReservationOrigine() { return reservationOrigine; }
    public void setReservationOrigine(Reservation reservationOrigine) { this.reservationOrigine = reservationOrigine; }

    @Override
    public String toString() {
        return "DetailVente{medicament=" + (medicament != null ? medicament.getNomMedicament() : null) +
                ", quantite=" + quantiteDetailVente + ", montant=" + montantDetailVente + "}";
    }
}
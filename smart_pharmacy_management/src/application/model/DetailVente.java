package application.model;

public class DetailVente {

    private int idDetail;
    private int idMedicament;
    private int idVente;
    private int quantite;
    private double prixUnitaire;
    private double montant;
    private String nomMedicament;
    private boolean ordonnanceVerifiee = false;

    public DetailVente() {
    }

    public DetailVente(int idMedicament, int quantite, double prixUnitaire) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0.");
        }
        if (prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix unitaire ne peut pas être négatif.");
        }
        this.idMedicament = idMedicament;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.montant = quantite * prixUnitaire;
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }
    public int getIdVente() { return idVente; }
    public void setIdVente(int idVente) { this.idVente = idVente; }
    public int getQuantite() { return quantite; }

    public void setQuantite(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être supérieure à 0.");
        }
        this.quantite = quantite;
        this.montant = this.quantite * this.prixUnitaire;
    }

    public double getPrixUnitaire() { return prixUnitaire; }

    public void setPrixUnitaire(double prixUnitaire) {
        if (prixUnitaire < 0) {
            throw new IllegalArgumentException("Le prix unitaire ne peut pas être négatif.");
        }
        this.prixUnitaire = prixUnitaire;
        this.montant = this.quantite * this.prixUnitaire;
    }

    public boolean isOrdonnanceVerifiee() { return ordonnanceVerifiee; }
    public void setOrdonnanceVerifiee(boolean ordonnanceVerifiee) { this.ordonnanceVerifiee = ordonnanceVerifiee; }

    // Recode la contrainte CHECK CHK_PRIX de DETAILVENTE (MONTANT <= QUANTITE * PRIXUNITAIRE)
    public void verifierCoherenceMontant() {
        double montantMaximal = quantite * prixUnitaire;
        if (montant > montantMaximal + 0.01) {
            throw new IllegalStateException(
                    "Incohérence détectée : le montant (" + montant + ") dépasse quantité × prix unitaire (" + montantMaximal + ").");
        }
    }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public String getNomMedicament() { return nomMedicament; }
    public void setNomMedicament(String nomMedicament) { this.nomMedicament = nomMedicament; }

    @Override
    public String toString() {
        return "DetailVente{idMedicament=" + idMedicament + ", quantite=" + quantite
                + ", prixUnitaire=" + prixUnitaire + ", montant=" + montant + "}";
    }
}
package application.model;

/**
 * Agrégat des ventes d'une catégorie de médicaments (quantité et CA),
 * pour le graphique « CA par catégorie ».
 */
public class CategorieVente {

    private final String nom;
    private final int quantite;
    private final double montant;

    public CategorieVente(String nom, int quantite, double montant) {
        this.nom = nom;
        this.quantite = quantite;
        this.montant = montant;
    }

    public String getNom() { return nom; }
    public int getQuantite() { return quantite; }
    public double getMontant() { return montant; }

    @Override
    public String toString() {
        return "CategorieVente{" + nom + ", " + quantite + " x " + montant + " €}";
    }
}
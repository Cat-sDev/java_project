package application.model;

/**
 * Agrégat « quantité et chiffre d'affaires » d'un médicament sur une
 * période donnée, pour le classement des meilleures/moins bonnes ventes.
 */
public class ProduitVendu {

    private final String nom;
    private final int quantite;
    private final double montant;

    public ProduitVendu(String nom, int quantite, double montant) {
        this.nom = nom;
        this.quantite = quantite;
        this.montant = montant;
    }

    public String getNom() { return nom; }
    public int getQuantite() { return quantite; }
    public double getMontant() { return montant; }

    @Override
    public String toString() {
        return "ProduitVendu{" + nom + ", " + quantite + " x " + montant + " €}";
    }
}
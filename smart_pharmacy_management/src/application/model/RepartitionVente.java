package application.model;

/**
 * Agrégat d'une tranche horaire ou d'un jour de semaine.
 * La clé permet de compléter les tranches sans vente à zéro.
 */
public record RepartitionVente(int cle, String libelle, int nombreVentes, double montant) {
}

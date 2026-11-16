package application.model;

/**
 * Indicateurs prêts à afficher pour une période : panier moyen, marge estimée
 * et taux de marge.
 */
public record IndicateursVentes(double chiffreAffaires, int nombreVentes, double panierMoyen,
                                double marge, double tauxMarge) {
}

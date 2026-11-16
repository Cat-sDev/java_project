package application.model;

/**
 * Agrégat brut d'une période : CA, nombre de ventes et coût d'achat des
 * médicaments vendus (calculé avec le prix d'achat actuel du catalogue).
 */
public record ResumeVentes(double chiffreAffaires, int nombreVentes, double coutMarchandises) {
}

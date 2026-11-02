package application.model;

import java.util.List;

/**
 * Synthèse du stock à un instant donné : valeur immobilisée, valeur potentielle
 * à la vente et volumétrie des alertes.
 */
public record ResumeStock(double valeurAchat, double valeurVente, int nombreProduits,
                          int ruptures, int stockFaible, int perimes,
                          int expirations30, int expirations60, int expirations90,
                          double valeurPerimes, double valeurExpirations30,
                          List<ProduitAlerte> alertes) {
}

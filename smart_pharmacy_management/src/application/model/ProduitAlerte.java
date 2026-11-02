package application.model;

import java.time.LocalDate;

/**
 * Produit nécessitant une attention particulière : rupture, stock faible,
 * périmé ou proche de la péremption.
 */
public record ProduitAlerte(String nom, int quantite, int seuil, LocalDate expiration,
                            Integer joursRestants, double valeurAchat, String statut) {
}

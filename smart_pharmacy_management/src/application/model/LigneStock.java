package application.model;

import java.time.LocalDate;

/**
 * Ligne de stock enrichie des informations nécessaires aux alertes :
 * seuil minimal, date de péremption et prix d'achat/vente.
 */
public record LigneStock(String nom, int quantite, int seuil, LocalDate expiration,
                         double prixAchat, double prixVente) {
}

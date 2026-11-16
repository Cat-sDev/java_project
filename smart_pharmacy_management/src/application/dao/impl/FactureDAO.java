package application.dao.impl;

import application.model.Facture;

import java.util.Set;

public interface FactureDAO {
    Facture trouverParVente(Integer idVente);
    Facture trouverOuCreerPourVente(Integer idVente, double montantTotal);

    // Ids des ventes dont la facture a déjà été imprimée ou exportée en PDF.
    Set<Integer> trouverIdsVentesEditees();

    // Marque la facture comme éditée (sans effet si elle l'est déjà : la date de première édition est conservée).
    void marquerEditee(Integer idFacture);
}
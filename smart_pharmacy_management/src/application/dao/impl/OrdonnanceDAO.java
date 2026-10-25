package application.dao.impl;

import application.model.Ordonnance;

public interface OrdonnanceDAO {

    Ordonnance trouverParId(Integer idOrdonnance);

    void modifierStatut(Integer idOrdonnance, String statut, Integer idPharmacien);
}

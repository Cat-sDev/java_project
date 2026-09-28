package application.dao.impl;

import application.model.Facture;

public interface FactureDAO {
    Facture trouverParVente(Integer idVente);
    Facture trouverOuCreerPourVente(Integer idVente, double montantTotal);
}
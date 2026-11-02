package application.dao.impl;

import application.model.Ordonnance;

import java.util.List;

public interface OrdonnanceDAO {

    void ajouter(Ordonnance ordonnance);

    Ordonnance trouverParId(Integer idOrdonnance);

    List<Ordonnance> trouverParClient(Integer idClient);

    List<Ordonnance> trouverEnAttenteSansReservation();

    int compterEnAttenteSansReservation();

    boolean aDesReservations(Integer idOrdonnance);

    void modifierStatut(Integer idOrdonnance, String statut, Integer idPharmacien);
}

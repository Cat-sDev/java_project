package application.dao.impl;

import application.model.DetailVente;
import application.model.Reservation;
import application.model.Vente;

import java.util.Date;
import java.util.List;

public interface VenteDAO {

    void enregistrerVente(Vente vente, List<DetailVente> lignes, List<Reservation> reservationsATraiter);
    Vente trouverParId(Integer idVente);
    List<Vente> trouverTous();
    List<Vente> trouverParPharmacien(Integer idPharmacien);
    List<Vente> trouverParClient(Integer idClient);
    List<Vente> trouverParPeriode(Date debut, Date fin);
    List<DetailVente> trouverLignesParVente(Integer idVente);
}
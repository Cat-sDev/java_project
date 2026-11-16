package application.dao.impl;

import application.model.Ordonnance;
import application.model.Reservation;
import application.model.ResumeCommande;
import application.model.ResumeDemandesClient;

import java.sql.Timestamp;
import java.util.List;

public interface ReservationDAO {
    void ajouter(List<Reservation> reservations);
    void ajouter(List<Reservation> reservations, Ordonnance ordonnance);
    void ajouterDepuisOrdonnance(List<Reservation> reservations, Ordonnance ordonnance);
    void confirmer(Integer idReservation, double prixUnitaire, Timestamp dateValidation);
    void figerPrixUnitaire(Integer idReservation, double prixUnitaire);
    void modifierStatut(List<Integer> idReservations, String nouveauStatut);
    int annulerExpirees(Timestamp limite);
    Reservation trouverParId(Integer idReservation);
    List<Reservation> trouverParClient(Integer idClient);
    List<Reservation> trouverParClientEtStatut(Integer idClient, String statut);
    List<Reservation> trouverParLot(Integer idLot);
    List<Reservation> trouverParLotEtClient(Integer idLot, Integer idClient);
    List<ResumeDemandesClient> resumerDemandesParClient();
    List<ResumeCommande> resumerLotsPourSuivi();
}
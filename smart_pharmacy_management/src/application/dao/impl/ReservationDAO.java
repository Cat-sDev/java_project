package application.dao.impl;

import application.model.Ordonnance;
import application.model.Reservation;
import application.model.ResumeDemandesClient;

import java.sql.Timestamp;
import java.util.List;

public interface ReservationDAO {
    void ajouter(List<Reservation> reservations);
    void ajouter(List<Reservation> reservations, Ordonnance ordonnance);
    void modifierStatut(List<Integer> idReservations, String nouveauStatut);
    int annulerExpirees(Timestamp limite);
    Reservation trouverParId(Integer idReservation);
    List<Reservation> trouverParClient(Integer idClient);
    List<Reservation> trouverParClientEtStatut(Integer idClient, String statut);
    List<ResumeDemandesClient> resumerDemandesParClient();
}
package application.dao.impl;

import application.model.Reservation;
import application.model.ResumeDemandesClient;

import java.util.List;

public interface ReservationDAO {
    void ajouter(List<Reservation> reservations);
    void modifierStatut(List<Integer> idReservations, String nouveauStatut);
    Reservation trouverParId(Integer idReservation);
    List<Reservation> trouverParClient(Integer idClient);
    List<Reservation> trouverParClientEtStatut(Integer idClient, String statut);
    List<ResumeDemandesClient> resumerDemandesParClient();
}
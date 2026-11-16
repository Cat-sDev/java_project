package application.service;

import application.dao.ReservationDAOImp;
import application.dao.impl.ReservationDAO;
import application.model.ResumeCommande;
import application.model.Vente;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.util.List;

public class VentesCommandesService {

    private final VenteService venteService = new VenteService();
    private final ReservationDAO reservationDAO = new ReservationDAOImp();

    public List<Vente> trouverVentes() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_FACTURE);
        return venteService.trouverVentesVisibles();
    }

    public List<ResumeCommande> trouverCommandes() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_FACTURE);
        return reservationDAO.resumerLotsPourSuivi();
    }
}

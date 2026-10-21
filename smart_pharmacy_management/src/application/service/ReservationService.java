package application.service;

import application.dao.ReservationDAOImp;
import application.dao.impl.ReservationDAO;
import application.exception.DAOException;
import application.model.*;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.util.List;

public class ReservationService {

    private final ReservationDAO reservationDAO = new ReservationDAOImp();
    private final StockService stockService = new StockService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    // --- Côté client (espace public) ---

    public void creerDemande(List<Reservation> lignes) {
        if (!SessionManager.estConnecte() || !"Client".equals(SessionManager.getUtilisateurConnecte().getRole())) {
            throw new DAOException("Vous devez être connecté en tant que client pour passer une commande.");
        }
        if (lignes == null || lignes.isEmpty()) {
            throw new DAOException("Votre panier est vide.");
        }

        Client client = (Client) SessionManager.getUtilisateurConnecte();
        for (Reservation ligne : lignes) {
            if (ligne.getQuantite() <= 0) {
                throw new DAOException("La quantité doit être supérieure à 0.");
            }
            Stock stock = stockService.trouverParMedicament(ligne.getMedicament().getIdMedicament());
            if (stock == null || stock.getQuantiteStockDisponible() < ligne.getQuantite()) {
                throw new DAOException("Quantité indisponible pour " + ligne.getMedicament().getNomMedicament() + ".");
            }
            ligne.setClient(client); // toujours le client connecté, jamais une valeur venant de l'écran
            ligne.setStatut(Reservation.STATUT_EN_ATTENTE);
        }
        reservationDAO.ajouter(lignes);
    }

    // Historique personnel du client (section 4.1.2 : "suivre une réservation").
    public List<Reservation> trouverMesDemandes() {
        return reservationDAO.trouverParClient(clientConnecte().getIdClient());
    }

    // --- Côté pharmacien (écran Vente) ---

    public List<Reservation> trouverEnAttente(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);
        return reservationDAO.trouverParClientEtStatut(client.getIdClient(), Reservation.STATUT_EN_ATTENTE);
    }

    public List<Reservation> trouverConfirmees(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);
        return reservationDAO.trouverParClientEtStatut(client.getIdClient(), Reservation.STATUT_CONFIRMEE);
    }

    // Section 4.6 : "le pharmacien vérifie la disponibilité et, le cas échéant,
    // la validité de l'ordonnance".
    public void confirmer(Integer idReservation, boolean ordonnanceVerifiee) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);

        Reservation reservation = reservationDAO.trouverParId(idReservation);
        if (reservation == null) throw new DAOException("Demande introuvable.");
        if (!Reservation.STATUT_EN_ATTENTE.equals(reservation.getStatut())) {
            throw new DAOException("Cette demande a déjà été traitée.");
        }
        if ("Ordonnance".equals(reservation.getMedicament().getTypeVente()) && !ordonnanceVerifiee) {
            throw new DAOException("L'ordonnance doit être vérifiée pour confirmer cette demande.");
        }

        // Vérification de disponibilité (le stock n'est PAS réservé : il ne baisse qu'à la vente).
        Stock stock = stockService.trouverParMedicament(reservation.getMedicament().getIdMedicament());
        if (stock == null || stock.getQuantiteStockDisponible() < reservation.getQuantite()) {
            throw new DAOException("Stock insuffisant pour " + reservation.getMedicament().getNomMedicament()
                    + " : demande impossible à confirmer.");
        }

        reservationDAO.modifierStatut(List.of(idReservation), Reservation.STATUT_CONFIRMEE);
        journalActiviteService.enregistrer("Demande n°" + idReservation
                + " confirmée (" + reservation.getMedicament().getNomMedicament() + ")");
    }

    public void refuser(Integer idReservation) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);

        Reservation reservation = reservationDAO.trouverParId(idReservation);
        if (reservation == null) throw new DAOException("Demande introuvable.");
        if (!Reservation.STATUT_EN_ATTENTE.equals(reservation.getStatut())) {
            throw new DAOException("Cette demande a déjà été traitée.");
        }
        reservationDAO.modifierStatut(List.of(idReservation), Reservation.STATUT_REFUSEE);
        journalActiviteService.enregistrer("Demande n°" + idReservation
                + " refusée (" + reservation.getMedicament().getNomMedicament() + ")");
    }

    // Réservé au pharmacien : la file des clients à traiter.
    public List<ResumeDemandesClient> resumerDemandes() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);
        return reservationDAO.resumerDemandesParClient();
    }

    private Client clientConnecte() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        if (!(utilisateur instanceof Client client)) {
            throw new DAOException("Cette action est réservée aux clients connectés.");
        }
        return client;
    }
}
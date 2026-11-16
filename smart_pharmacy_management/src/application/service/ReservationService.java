package application.service;

import application.dao.ClientDAOImpl;
import application.dao.OrdonnanceDAOImp;
import application.dao.PaiementDAOImp;
import application.dao.ReservationDAOImp;
import application.dao.impl.PaiementDAO;
import application.dao.impl.OrdonnanceDAO;
import application.dao.impl.ReservationDAO;
import application.exception.DAOException;
import application.model.*;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.io.File;
import java.sql.Timestamp;
import java.util.List;

public class ReservationService {

    public static final int DELAI_EXPIRATION_HEURES = 3;

    private final ReservationDAO reservationDAO = new ReservationDAOImp();
    private final PaiementDAO paiementDAO = new PaiementDAOImp();
    private final OrdonnanceDAO ordonnanceDAO = new OrdonnanceDAOImp();
    private final ClientDAOImpl clientDAO = new ClientDAOImpl();
    private final StockService stockService = new StockService();
    private final MedicamentService medicamentService = new MedicamentService();
    private final OrdonnanceService ordonnanceService = new OrdonnanceService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    // --- Côté client (espace public) ---

    public void creerDemande(List<Reservation> lignes) {
        creerDemande(lignes, null);
    }

    public void creerDemande(List<Reservation> lignes, File fichierOrdonnance) {
        if (!SessionManager.estConnecte() || !"Client".equals(SessionManager.getUtilisateurConnecte().getRole())) {
            throw new DAOException("Vous devez être connecté en tant que client pour passer une commande.");
        }
        if (lignes == null || lignes.isEmpty()) {
            throw new DAOException("Votre panier est vide.");
        }

        Client client = (Client) SessionManager.getUtilisateurConnecte();
        boolean ordonnanceRequise = lignes.stream()
                .anyMatch(ligne -> ligne.getMedicament() != null
                        && "Ordonnance".equals(ligne.getMedicament().getTypeVente()));
        if (ordonnanceRequise && fichierOrdonnance == null) {
            throw new DAOException("Une ordonnance est obligatoire pour les médicaments sur ordonnance.");
        }

        Ordonnance ordonnance = null;
        if (fichierOrdonnance != null) {
            ordonnance = ordonnanceService.preparer(fichierOrdonnance);
            ordonnance.setIdClient(client.getIdClient());
        }

        for (Reservation ligne : lignes) {
            if (ligne.getMedicament() == null || ligne.getMedicament().getIdMedicament() == null) {
                throw new DAOException("Médicament invalide dans le panier.");
            }
            if (ligne.getQuantite() <= 0) {
                throw new DAOException("La quantité doit être supérieure à 0.");
            }
            if (medicamentService.estExpire(ligne.getMedicament())) {
                throw new DAOException("Le médicament " + ligne.getMedicament().getNomMedicament()
                        + " est expiré et ne peut pas être réservé.");
            }
            Stock stock = stockService.trouverParMedicament(ligne.getMedicament().getIdMedicament());
            if (stock == null || stock.getQuantiteStockDisponible() < ligne.getQuantite()) {
                throw new DAOException("Quantité indisponible pour " + ligne.getMedicament().getNomMedicament() + ".");
            }
            ligne.setClient(client);
            ligne.setStatut(Reservation.STATUT_EN_ATTENTE);
        }
        reservationDAO.ajouter(lignes, ordonnance);
        journalActiviteService.enregistrer("Demande de réservation envoyée ("
                + lignes.size() + " ligne(s)"
                + (ordonnance != null ? ", ordonnance jointe" : "") + ")");
    }

    // --- Côté pharmacien : transformer une ordonnance en réservations confirmées ---

    public void creerDepuisOrdonnance(Integer idOrdonnance, List<Reservation> lignes) {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        AccessControl.exiger(utilisateur, Permission.GERER_ORDONNANCE);
        if (lignes == null || lignes.isEmpty()) {
            throw new DAOException("La préparation doit contenir au moins un médicament.");
        }

        Ordonnance ordonnance = ordonnanceService.trouverParId(idOrdonnance);
        if (ordonnance == null) {
            throw new DAOException("Ordonnance introuvable.");
        }
        if (!Ordonnance.STATUT_EN_ATTENTE.equals(ordonnance.getStatut())) {
            throw new DAOException("Cette ordonnance a déjà été traitée.");
        }
        if (ordonnanceDAO.aDesReservations(idOrdonnance)) {
            throw new DAOException("Cette ordonnance est déjà associée à une réservation.");
        }

        Client client = ordonnance.getClient() != null
                ? ordonnance.getClient() : clientDAO.trouverParId(ordonnance.getIdClient());
        if (client == null) {
            throw new DAOException("Le client de l'ordonnance est introuvable.");
        }

        for (Reservation ligne : lignes) {
            if (ligne.getMedicament() == null || ligne.getMedicament().getIdMedicament() == null) {
                throw new DAOException("Médicament invalide dans la préparation.");
            }
            if (ligne.getQuantite() <= 0) {
                throw new DAOException("La quantité doit être supérieure à 0.");
            }
            if (medicamentService.estExpire(ligne.getMedicament())) {
                throw new DAOException("Le médicament " + ligne.getMedicament().getNomMedicament()
                        + " est expiré et ne peut pas être réservé.");
            }
            Stock stock = stockService.trouverParMedicament(ligne.getMedicament().getIdMedicament());
            if (stock == null || stock.getQuantiteStockDisponible() < ligne.getQuantite()) {
                throw new DAOException("Quantité indisponible pour "
                        + ligne.getMedicament().getNomMedicament() + ".");
            }
            ligne.setClient(client);
            ligne.setStatut(Reservation.STATUT_CONFIRMEE);
        }

        ordonnance.setIdPharmacien(utilisateur.getIdUser());
        reservationDAO.ajouterDepuisOrdonnance(lignes, ordonnance);
        journalActiviteService.enregistrer("Ordonnance n°" + idOrdonnance
                + " validée et transformée en " + lignes.size() + " réservation(s)");
    }

    // Historique personnel du client (section 4.1.2 : "suivre une réservation").
    public List<Reservation> trouverMesDemandes() {
        Client client = clientConnecte();
        AccessControl.exiger(client, Permission.CONSULTER_HISTORIQUE);
        annulerExpirees();
        return reservationDAO.trouverParClient(client.getIdClient());
    }

    public ReservationGroupe trouverMonLot(Integer idLot) {
        Client client = clientConnecte();
        AccessControl.exiger(client, Permission.TELECHARGER_FACTURE);
        if (idLot == null) {
            throw new DAOException("Commande introuvable.");
        }
        annulerExpirees();
        List<Reservation> lignes = reservationDAO.trouverParLotEtClient(idLot, client.getIdClient());
        if (lignes.isEmpty()) {
            throw new DAOException("Cette commande est introuvable.");
        }
        return new ReservationGroupe(idLot, lignes);
    }

    // --- Côté pharmacien (écran Vente) ---

    public List<Reservation> trouverEnAttente(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_RESERVATION);
        annulerExpirees();
        return reservationDAO.trouverParClientEtStatut(client.getIdClient(), Reservation.STATUT_EN_ATTENTE);
    }

    public List<Reservation> trouverConfirmees(Client client) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_RESERVATION);
        annulerExpirees();
        return reservationDAO.trouverParClientEtStatut(client.getIdClient(), Reservation.STATUT_CONFIRMEE);
    }

    // Section 4.6 : "le pharmacien vérifie la disponibilité et, le cas échéant,
    // la validité de l'ordonnance".
    public void confirmer(Integer idReservation, boolean ordonnanceVerifiee) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_RESERVATION);
        annulerExpirees();

        Reservation reservation = reservationDAO.trouverParId(idReservation);
        verifierDemandeEnAttente(reservation);
        if ("Ordonnance".equals(reservation.getMedicament().getTypeVente())) {
            if (reservation.getIdOrdonnance() != null) {
                Ordonnance ordonnance = ordonnanceService.trouverParId(reservation.getIdOrdonnance());
                if (Ordonnance.STATUT_REFUSEE.equals(ordonnance.getStatut())) {
                    throw new DAOException("Cette ordonnance a été refusée : la demande ne peut pas être confirmée.");
                }
                if (!Ordonnance.STATUT_VALIDEE.equals(ordonnance.getStatut())) {
                    throw new DAOException("L'ordonnance doit être consultée et validée avant de confirmer cette demande.");
                }
            } else if (!ordonnanceVerifiee) {
                throw new DAOException("L'ordonnance doit être vérifiée pour confirmer cette demande.");
            }
        }
        if (medicamentService.estExpire(reservation.getMedicament())) {
            throw new DAOException("Ce médicament est expiré : la demande ne peut pas être confirmée.");
        }

        // Vérification de disponibilité (le stock n'est PAS réservé : il ne baisse qu'à la vente).
        Stock stock = stockService.trouverParMedicament(reservation.getMedicament().getIdMedicament());
        if (stock == null || stock.getQuantiteStockDisponible() < reservation.getQuantite()) {
            throw new DAOException("Stock insuffisant pour " + reservation.getMedicament().getNomMedicament()
                    + " : demande impossible à confirmer.");
        }

        double prixUnitaire = reservation.getMedicament().getPrixDeVenteMedicament();
        Timestamp dateValidation = new Timestamp(System.currentTimeMillis());
        reservationDAO.confirmer(idReservation, prixUnitaire, dateValidation);
        reservation.setPrixUnitaire(prixUnitaire);
        reservation.setDateValidation(dateValidation);
        reservation.setStatut(Reservation.STATUT_CONFIRMEE);
        journalActiviteService.enregistrer(reservation.getNumeroReservation()
                + " : " + reservation.getMedicament().getNomMedicament() + " validé");
    }

    public void refuser(Integer idReservation) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_RESERVATION);
        annulerExpirees();

        Reservation reservation = reservationDAO.trouverParId(idReservation);
        verifierDemandeEnAttente(reservation);
        reservationDAO.modifierStatut(List.of(idReservation), Reservation.STATUT_REFUSEE);
        journalActiviteService.enregistrer(reservation.getNumeroReservation()
                + " : " + reservation.getMedicament().getNomMedicament() + " non validé");
    }

    // Réservé au pharmacien : la file des clients à traiter.
    public List<ResumeDemandesClient> resumerDemandes() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.GERER_RESERVATION);
        annulerExpirees();
        return reservationDAO.resumerDemandesParClient();
    }

    public int annulerExpirees() {
        Timestamp maintenant = new Timestamp(System.currentTimeMillis());
        paiementDAO.expirerEnAttente(maintenant);
        Timestamp limite = new Timestamp(maintenant.getTime()
                - DELAI_EXPIRATION_HEURES * 60L * 60L * 1000L);
        int nombre = reservationDAO.annulerExpirees(limite);
        if (nombre > 0) {
            journalActiviteService.enregistrer(nombre + " ligne(s) de réservation annulée(s) après "
                    + DELAI_EXPIRATION_HEURES + "h");
        }
        return nombre;
    }

    private void verifierDemandeEnAttente(Reservation reservation) {
        if (reservation == null) throw new DAOException("Demande introuvable.");
        if (Reservation.STATUT_ANNULEE.equals(reservation.getStatut())) {
            throw new DAOException("Cette demande a expiré après " + DELAI_EXPIRATION_HEURES
                    + "h et a été annulée automatiquement.");
        }
        if (!Reservation.STATUT_EN_ATTENTE.equals(reservation.getStatut())) {
            throw new DAOException("Cette demande a déjà été traitée.");
        }
    }

    private Client clientConnecte() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        if (!(utilisateur instanceof Client client)) {
            throw new DAOException("Cette action est réservée aux clients connectés.");
        }
        return client;
    }
}
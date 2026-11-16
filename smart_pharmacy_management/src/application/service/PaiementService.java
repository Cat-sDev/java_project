package application.service;

import application.dao.PaiementDAOImp;
import application.dao.ReservationDAOImp;
import application.dao.impl.PaiementDAO;
import application.dao.impl.ReservationDAO;
import application.exception.DAOException;
import application.model.Client;
import application.model.Paiement;
import application.model.Reservation;
import application.model.Utilisateur;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class PaiementService {

    private static final int EXPIRATION_MOBILE_MINUTES = 15;
    private static final int EXPIRATION_CASH_HEURES = 24;
    private static final Set<String> MOYENS = Set.of(
            Paiement.MOYEN_WAVE, Paiement.MOYEN_ORANGE_MONEY, Paiement.MOYEN_CASH);

    private final PaiementDAO paiementDAO = new PaiementDAOImp();
    private final ReservationDAO reservationDAO = new ReservationDAOImp();
    private final ReservationService reservationService = new ReservationService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    public Paiement initier(Integer idLot, String moyen) {
        Client client = clientConnecte();
        AccessControl.exiger(client, Permission.PAYER_COMMANDE);
        verifierMoyen(moyen);
        reservationService.annulerExpirees();

        List<Reservation> lignes = chargerLotFacturable(idLot);
        verifierProprietaire(lignes, client.getIdClient());
        figerPrixManquants(lignes);

        Timestamp maintenant = new Timestamp(System.currentTimeMillis());
        paiementDAO.expirerEnAttente(maintenant);

        Paiement existant = paiementDAO.trouverParLot(idLot);
        if (existant != null) {
            if (existant.estConfirme()) {
                throw new DAOException("Cette commande est déjà payée.");
            }
            if (existant.getIdVente() != null) {
                throw new DAOException("Cette commande est déjà liée à une vente.");
            }
        }

        boolean cash = Paiement.MOYEN_CASH.equals(moyen);
        Timestamp expiration = new Timestamp(maintenant.getTime()
                + (cash ? EXPIRATION_CASH_HEURES * 60L * 60L * 1000L
                        : EXPIRATION_MOBILE_MINUTES * 60L * 1000L));

        Paiement paiement = existant == null ? new Paiement() : existant;
        paiement.setIdLot(idLot);
        paiement.setIdClient(client.getIdClient());
        paiement.setNumeroFacture(numeroFacture(idLot));
        paiement.setMontant(montantFacturable(lignes));
        paiement.setMoyen(moyen);
        paiement.setStatut(Paiement.STATUT_EN_ATTENTE);
        paiement.setDateCreation(maintenant);
        paiement.setDateExpiration(expiration);
        paiement.setDateConfirmation(null);
        paiement.setIdPharmacien(null);
        if (paiement.getReference() == null || paiement.getReference().isBlank()) {
            paiement.setReference(genererReference(idLot));
        }

        if (existant == null) {
            paiementDAO.creer(paiement);
        } else if (!paiementDAO.mettreAJourEnAttente(paiement)) {
            throw new DAOException("Ce paiement ne peut plus être modifié.");
        }

        journalActiviteService.enregistrer("Paiement " + paiement.getLibelleMoyen()
                + " initié pour la commande " + paiement.getNumeroReservation());
        return paiementDAO.trouverParLot(idLot);
    }

    public Paiement confirmerParSimulation(String reference) {
        Client client = clientConnecte();
        AccessControl.exiger(client, Permission.PAYER_COMMANDE);

        Paiement paiement = paiementDAO.trouverParReference(reference);
        if (paiement == null || !client.getIdClient().equals(paiement.getIdClient())) {
            throw new DAOException("Paiement introuvable.");
        }
        if (paiement.estConfirme()) {
            return paiement;
        }
        if (Paiement.MOYEN_CASH.equals(paiement.getMoyen())) {
            throw new DAOException("Un paiement en espèces doit être confirmé par le pharmacien.");
        }

        Timestamp maintenant = new Timestamp(System.currentTimeMillis());
        paiementDAO.expirerEnAttente(maintenant);
        paiement = paiementDAO.trouverParReference(reference);
        if (paiement == null) {
            throw new DAOException("Paiement introuvable.");
        }
        if (paiement.estConfirme()) {
            return paiement;
        }
        if (!paiement.estEnAttente()) {
            throw new DAOException("Ce paiement a expiré. Relancez le paiement.");
        }
        if (!paiementDAO.confirmerSimulation(paiement.getIdPaiement(), maintenant)) {
            throw new DAOException("Ce paiement a expiré. Relancez le paiement.");
        }

        journalActiviteService.enregistrer("Paiement " + paiement.getLibelleMoyen()
                + " confirmé (simulation) pour la commande " + paiement.getNumeroReservation());
        return paiementDAO.trouverParReference(reference);
    }

    public Paiement confirmerEspeces(Integer idLot) {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        AccessControl.exiger(utilisateur, Permission.ENCAISSER_PAIEMENT);
        reservationService.annulerExpirees();

        List<Reservation> lignes = chargerLotFacturable(idLot);
        figerPrixManquants(lignes);
        Timestamp maintenant = new Timestamp(System.currentTimeMillis());
        paiementDAO.expirerEnAttente(maintenant);

        Paiement existant = paiementDAO.trouverParLot(idLot);
        if (existant != null) {
            if (existant.estConfirme()) {
                throw new DAOException("Cette commande est déjà payée.");
            }
            if (existant.getIdVente() != null) {
                throw new DAOException("Cette commande est déjà liée à une vente.");
            }
            if (!paiementDAO.confirmerEspeces(existant.getIdPaiement(),
                    utilisateur.getIdUser(), maintenant)) {
                throw new DAOException("Ce paiement vient d'être confirmé par un autre poste.");
            }
        } else {
            Client client = lignes.get(0).getClient();
            if (client == null || client.getIdClient() == null) {
                throw new DAOException("Le client de la commande est introuvable.");
            }
            Paiement paiement = new Paiement();
            paiement.setIdLot(idLot);
            paiement.setIdClient(client.getIdClient());
            paiement.setNumeroFacture(numeroFacture(idLot));
            paiement.setMontant(montantFacturable(lignes));
            paiement.setMoyen(Paiement.MOYEN_CASH);
            paiement.setStatut(Paiement.STATUT_CONFIRME);
            paiement.setReference(genererReference(idLot));
            paiement.setDateCreation(maintenant);
            paiement.setDateConfirmation(maintenant);
            paiement.setIdPharmacien(utilisateur.getIdUser());
            paiementDAO.creer(paiement);
        }

        journalActiviteService.enregistrer("Paiement en espèces confirmé pour la commande R-"
                + String.format(Locale.ROOT, "%05d", idLot));
        return paiementDAO.trouverParLot(idLot);
    }

    public Paiement trouverPourLotClient(Integer idLot) {
        Client client = clientConnecte();
        if (!AccessControl.possede(client, Permission.PAYER_COMMANDE)
                && !AccessControl.possede(client, Permission.TELECHARGER_FACTURE)) {
            throw new DAOException("Accès refusé.");
        }
        verifierProprietaire(chargerLot(idLot), client.getIdClient());
        return paiementDAO.trouverParLot(idLot);
    }

    public Paiement trouverPourLotPharmacie(Integer idLot) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(),
                Permission.ENCAISSER_PAIEMENT);
        return paiementDAO.trouverParLot(idLot);
    }

    public void verifierPaiementPourVente(Integer idLot) {
        Paiement paiement = paiementDAO.trouverParLot(idLot);
        if (paiement == null || !paiement.estConfirme()) {
            throw new DAOException("Le paiement de la commande R-"
                    + String.format(Locale.ROOT, "%05d", idLot)
                    + " doit être confirmé avant d'enregistrer la vente.");
        }
        if (paiement.getIdVente() != null) {
            throw new DAOException("La commande R-" + String.format(Locale.ROOT, "%05d", idLot)
                    + " est déjà liée à une vente.");
        }
    }

    public void verifierRetraitAutorise(Integer idLot) {
        if (idLot == null) return;
        Paiement paiement = paiementDAO.trouverParLot(idLot);
        if (paiement != null && (paiement.estConfirme() || paiement.estEnAttente())) {
            throw new DAOException("La commande R-" + String.format(Locale.ROOT, "%05d", idLot)
                    + " a un paiement en cours ou confirmé : elle ne peut pas être retirée.");
        }
    }

    private List<Reservation> chargerLot(Integer idLot) {
        if (idLot == null) {
            throw new DAOException("Commande introuvable.");
        }
        List<Reservation> lignes = reservationDAO.trouverParLot(idLot);
        if (lignes.isEmpty()) {
            throw new DAOException("Cette commande est introuvable.");
        }
        return lignes;
    }

    private List<Reservation> chargerLotFacturable(Integer idLot) {
        List<Reservation> lignes = chargerLot(idLot);
        if (lignes.stream().anyMatch(l -> Reservation.STATUT_EN_ATTENTE.equals(l.getStatut()))) {
            throw new DAOException("La commande n'est pas encore entièrement traitée.");
        }
        if (lignes.stream().anyMatch(l -> Reservation.STATUT_VENDUE.equals(l.getStatut()))) {
            throw new DAOException("Cette commande a déjà été vendue.");
        }
        if (lignes.stream().noneMatch(l -> Reservation.STATUT_CONFIRMEE.equals(l.getStatut()))) {
            throw new DAOException("Aucune ligne validée ne peut être payée pour cette commande.");
        }
        return lignes;
    }

    private void verifierProprietaire(List<Reservation> lignes, Integer idClient) {
        if (lignes.stream().anyMatch(l -> l.getClient() == null
                || !idClient.equals(l.getClient().getIdClient()))) {
            throw new DAOException("Cette commande ne vous appartient pas.");
        }
    }

    private void figerPrixManquants(List<Reservation> lignes) {
        for (Reservation ligne : lignes) {
            if (Reservation.STATUT_CONFIRMEE.equals(ligne.getStatut())
                    && ligne.getPrixUnitaire() == null) {
                double prix = ligne.getPrixUnitaireEffectif();
                reservationDAO.figerPrixUnitaire(ligne.getIdReservation(), prix);
                ligne.setPrixUnitaire(prix);
            }
        }
    }

    private double montantFacturable(List<Reservation> lignes) {
        return lignes.stream()
                .filter(l -> Reservation.STATUT_CONFIRMEE.equals(l.getStatut()))
                .mapToDouble(Reservation::getMontant)
                .sum();
    }

    private void verifierMoyen(String moyen) {
        if (moyen == null || !MOYENS.contains(moyen)) {
            throw new DAOException("Moyen de paiement invalide.");
        }
    }

    private String numeroFacture(Integer idLot) {
        return String.format(Locale.ROOT, "FAC-R-%05d", idLot);
    }

    private String genererReference(Integer idLot) {
        return String.format(Locale.ROOT, "PAY-%05d-%s", idLot,
                UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
    }

    private Client clientConnecte() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        if (!(utilisateur instanceof Client client)) {
            throw new DAOException("Cette action est réservée aux clients connectés.");
        }
        return client;
    }
}

package application.service;

import application.dao.VenteDAOImp;
import application.dao.impl.VenteDAO;
import application.exception.DAOException;
import application.model.*;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VenteService {

    private final VenteDAO venteDAO = new VenteDAOImp();
    private final MedicamentService medicamentService = new MedicamentService();
    private final PaiementService paiementService = new PaiementService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    // demandesConfirmeesChargees : toutes les demandes "Confirmée" affichées à l'écran.
    // Celles qui ne figurent plus dans les lignes ont été retirées par le pharmacien
    // => elles passent à "Refusée" dans la même transaction que la vente.
    public Vente enregistrerVente(Client client, List<DetailVente> lignes,
                                  List<Reservation> demandesConfirmeesChargees) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);

        if (client == null) {
            throw new DAOException("Veuillez sélectionner un client.");
        }
        if (lignes == null || lignes.isEmpty()) {
            throw new DAOException("Le panier est vide.");
        }

        for (DetailVente ligne : lignes) {
            validerLigne(ligne, client);
        }

        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        if (!(connecte instanceof Pharmacien)) {
            throw new DAOException("Seul un pharmacien peut enregistrer une vente.");
        }

        List<Reservation> aTraiter = preparerDemandes(lignes, demandesConfirmeesChargees);

        Vente vente = new Vente(client, new Date(), 0);
        vente.setPharmacien((Pharmacien) connecte);

        venteDAO.enregistrerVente(vente, lignes, aTraiter);
        journalActiviteService.enregistrer("Vente enregistrée (client : " + client.getPrenom() + " " + client.getNom() + ")");
        return vente;
    }

    private void validerLigne(DetailVente ligne, Client client) {
        if (ligne.getQuantiteDetailVente() <= 0) {
            throw new DAOException("La quantité doit être supérieure à 0.");
        }
        if (ligne.getPrixUnitaire() < 0) {
            throw new DAOException("Le prix unitaire ne peut pas être négatif.");
        }

        // Sections 4.6 / 10 : vérification de la prescription.
        if ("Ordonnance".equals(ligne.getMedicament().getTypeVente()) && !ligne.isOrdonnanceVerifiee()) {
            throw new DAOException("L'ordonnance pour \"" + ligne.getMedicament().getNomMedicament()
                    + "\" n'a pas été vérifiée.");
        }
        if ("Ordonnance".equals(ligne.getMedicament().getTypeVente())) {
            journalActiviteService.enregistrer("Ordonnance vérifiée pour \"" + ligne.getMedicament().getNomMedicament() + "\"");
        }

        // Section 10 : "Un médicament expiré ne doit pas être vendu."
        if (medicamentService.estExpire(ligne.getMedicament())) {
            throw new DAOException("Le médicament \"" + ligne.getMedicament().getNomMedicament()
                    + "\" est expiré : vente refusée.");
        }

        Reservation origine = ligne.getReservationOrigine();
        if (origine != null) {
            if (!origine.getClient().getIdClient().equals(client.getIdClient())) {
                throw new DAOException("Une demande d'un autre client ne peut pas être vendue ici.");
            }
            if (ligne.getQuantiteDetailVente() > origine.getQuantite()) {
                throw new DAOException("La quantité vendue de \"" + ligne.getMedicament().getNomMedicament()
                        + "\" dépasse la quantité demandée (" + origine.getQuantite() + ").");
            }
            if (ligne.getQuantiteDetailVente() != origine.getQuantite()) {
                throw new DAOException("La quantité d'une demande confirmée ne peut pas être modifiée.");
            }
            if (Math.abs(ligne.getPrixUnitaire() - origine.getPrixUnitaireEffectif()) > 0.001) {
                throw new DAOException("Le prix d'une demande confirmée ne peut pas être modifié.");
            }
            paiementService.verifierPaiementPourVente(origine.getIdLot());
        }
    }

    private List<Reservation> preparerDemandes(List<DetailVente> lignes, List<Reservation> chargees) {
        List<Reservation> aTraiter = new ArrayList<>();
        Set<Integer> idsVendus = new HashSet<>();

        for (DetailVente ligne : lignes) {
            Reservation origine = ligne.getReservationOrigine();
            if (origine == null) continue;
            if (!idsVendus.add(origine.getIdReservation())) {
                throw new DAOException("Une même demande ne peut pas apparaître deux fois dans la vente.");
            }
            origine.setQuantite(ligne.getQuantiteDetailVente()); // quantité réellement vendue
            origine.setStatut(Reservation.STATUT_VENDUE);
            aTraiter.add(origine);
        }

        if (chargees != null) {
            for (Reservation demande : chargees) {
                if (!idsVendus.contains(demande.getIdReservation())) {
                    paiementService.verifierRetraitAutorise(demande.getIdLot());
                    demande.setStatut(Reservation.STATUT_REFUSEE);
                    aTraiter.add(demande);
                }
            }
        }
        return aTraiter;
    }



    // Historique personnel : le client ne consulte que ses propres ventes.
    public List<Vente> trouverMesAchats() {
        Client client = clientConnecte();
        AccessControl.exiger(client, Permission.CONSULTER_HISTORIQUE);
        return venteDAO.trouverParClient(client.getIdClient());
    }

    public List<Vente> trouverTous() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);
        return venteDAO.trouverTous();
    }

    public List<Vente> trouverVentesVisibles() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        AccessControl.exiger(utilisateur, Permission.CONSULTER_FACTURE);
        if (utilisateur instanceof Pharmacien pharmacien) {
            Integer idPharmacien = pharmacien.getIdUser() != null
                    ? pharmacien.getIdUser() : pharmacien.getIdPharmacien();
            return idPharmacien == null ? List.of() : venteDAO.trouverParPharmacien(idPharmacien);
        }
        return venteDAO.trouverTous();
    }

    public List<Vente> trouverAchatsDuClient(Client client) {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        if (connecte == null) {
            throw new DAOException("Vous devez être connecté.");
        }
        if (client == null || client.getIdClient() == null) {
            throw new DAOException("Client invalide.");
        }
        if (connecte instanceof Client clientConnecte) {
            if (!clientConnecte.getIdClient().equals(client.getIdClient())) {
                throw new DAOException("Vous ne pouvez consulter que votre propre historique.");
            }
        } else {
            AccessControl.exiger(connecte, Permission.CONSULTER_HISTORIQUE);
        }
        return venteDAO.trouverParClient(client.getIdClient());
    }

    public List<DetailVente> trouverLignes(Integer idVente) {
        Utilisateur connecte = SessionManager.getUtilisateurConnecte();
        if (connecte == null) {
            throw new DAOException("Vous devez être connecté.");
        }
        if (connecte instanceof Client client) {
            Vente vente = venteDAO.trouverParId(idVente);
            if (vente == null || !vente.getClient().getIdClient().equals(client.getIdClient())) {
                throw new DAOException("Cette vente n'existe pas ou ne vous appartient pas.");
            }
        } else if (!AccessControl.possede(connecte, Permission.GERER_CLIENTS)
                && !AccessControl.possede(connecte, Permission.ENREGISTRER_VENTE)
                && !AccessControl.possede(connecte, Permission.CONSULTER_FACTURE)
                && !AccessControl.possede(connecte, Permission.CONSULTER_HISTORIQUE)) {
            throw new DAOException("Accès refusé.");
        }
        return venteDAO.trouverLignesParVente(idVente);
    }

    private Client clientConnecte() {
        Utilisateur utilisateur = SessionManager.getUtilisateurConnecte();
        if (!(utilisateur instanceof Client client)) {
            throw new DAOException("Cette action est réservée aux clients connectés.");
        }
        return client;
    }

    public Vente trouverParId(Integer idVente) {
        return venteDAO.trouverParId(idVente);
    }
}
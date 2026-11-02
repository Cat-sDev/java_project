package application.service;

import application.exception.DAOException;
import application.model.FactureCommande;
import application.model.Paiement;
import application.model.Reservation;
import application.model.ReservationGroupe;

import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;

public class FactureCommandeService {

    private final ReservationService reservationService = new ReservationService();
    private final PaiementService paiementService = new PaiementService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    public FactureCommande preparer(Integer idLot) {
        ReservationGroupe groupe = reservationService.trouverMonLot(idLot);
        if (groupe.compter(Reservation.STATUT_EN_ATTENTE) > 0) {
            throw new DAOException("La commande n'est pas encore entièrement traitée : "
                    + "toutes les demandes doivent être validées ou refusées.");
        }
        if (groupe.getLignesFacturables().isEmpty()) {
            throw new DAOException("Aucune ligne validée ne peut être facturée pour cette commande.");
        }

        List<FactureCommande.Ligne> lignes = groupe.getLignesFacturables().stream()
                .map(ligne -> new FactureCommande.Ligne(
                        ligne.getMedicament() == null ? "" : ligne.getMedicament().getNomMedicament(),
                        ligne.getQuantite(),
                        ligne.getPrixUnitaireEffectif(),
                        ligne.getMontant()))
                .toList();

        String client = groupe.getLignes().get(0).getClient() == null
                ? "" : groupe.getLignes().get(0).getClient().getNomComplet();
        Timestamp date = groupe.getDateValidation();
        if (date == null) {
            date = new Timestamp(System.currentTimeMillis());
        }
        boolean partielle = groupe.estPartielle();
        boolean vendue = groupe.aDesLignesVendues();
        Paiement paiement = paiementService.trouverPourLotClient(groupe.getIdLot());
        boolean payee = vendue || (paiement != null && paiement.estConfirme());
        String moyen = paiement != null ? paiement.getLibelleMoyen()
                : (vendue ? "au comptoir" : "");

        String noteLigne1;
        String noteLigne2;
        if (payee) {
            noteLigne1 = "au comptoir".equals(moyen)
                    ? "Facture acquittée au comptoir."
                    : "Facture acquittée par " + moyen + ".";
            noteLigne2 = "Conservez ce document pour tout échange.";
        } else if (partielle) {
            noteLigne1 = "Facture des lignes validées. Les lignes non";
            noteLigne2 = "validées ne sont pas facturées. À régler auprès de la pharmacie.";
        } else {
            noteLigne1 = "Facture de commande confirmée. À régler auprès";
            noteLigne2 = "de la pharmacie. Conservez ce document.";
        }

        return new FactureCommande(
                groupe.getIdLot(),
                String.format(Locale.ROOT, "FAC-R-%05d", groupe.getIdLot()),
                date,
                client,
                "Service pharmacie",
                groupe.getMontantFacturable(),
                lignes,
                partielle,
                payee,
                moyen,
                noteLigne1,
                noteLigne2);
    }

    public void journaliserTelechargement(FactureCommande facture) {
        journalActiviteService.enregistrer("Facture " + facture.getNumero()
                + " téléchargée par le client");
    }
}

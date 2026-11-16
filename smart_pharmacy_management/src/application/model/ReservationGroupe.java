package application.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class ReservationGroupe {

    private final Integer idLot;
    private final List<Reservation> lignes;

    public ReservationGroupe(Integer idLot, List<Reservation> lignes) {
        this.idLot = idLot;
        this.lignes = new ArrayList<>(lignes);
    }

    public Integer getIdLot() { return idLot; }

    public String getNumeroReservation() {
        return idLot == null ? "R-?" : String.format(Locale.ROOT, "R-%05d", idLot);
    }

    public Timestamp getDateReservation() {
        return lignes.stream()
                .map(Reservation::getDateReservation)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    public Timestamp getDateValidation() {
        return getLignesFacturables().stream()
                .map(Reservation::getDateValidation)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(getDateReservation());
    }

    public List<Reservation> getLignes() { return lignes; }

    public List<Reservation> getLignesFacturables() {
        return lignes.stream()
                .filter(ligne -> Reservation.STATUT_CONFIRMEE.equals(ligne.getStatut())
                        || Reservation.STATUT_VENDUE.equals(ligne.getStatut()))
                .toList();
    }

    public boolean estFacturable() {
        return !getLignesFacturables().isEmpty()
                && compter(Reservation.STATUT_EN_ATTENTE) == 0;
    }

    public boolean aDesLignesVendues() {
        return compter(Reservation.STATUT_VENDUE) > 0;
    }

    public boolean estPartielle() {
        return estFacturable()
                && (compter(Reservation.STATUT_REFUSEE) > 0
                || compter(Reservation.STATUT_ANNULEE) > 0);
    }

    public double getMontantFacturable() {
        return getLignesFacturables().stream()
                .mapToDouble(Reservation::getMontant)
                .sum();
    }

    public int getNombreMedicaments() { return lignes.size(); }

    public int getQuantiteTotale() {
        return lignes.stream().mapToInt(Reservation::getQuantite).sum();
    }

    public long compter(String statut) {
        return lignes.stream().filter(ligne -> statut.equals(ligne.getStatut())).count();
    }

    public String getResumeValidation() {
        List<String> elements = new ArrayList<>();
        ajouter(elements, compter(Reservation.STATUT_CONFIRMEE) + compter(Reservation.STATUT_VENDUE),
                "validé", "validés");
        ajouter(elements, compter(Reservation.STATUT_REFUSEE), "non validé", "non validés");
        ajouter(elements, compter(Reservation.STATUT_ANNULEE), "annulé", "annulés");
        ajouter(elements, compter(Reservation.STATUT_EN_ATTENTE), "en attente", "en attente");
        return elements.isEmpty() ? "Aucun médicament" : String.join(" · ", elements);
    }

    private void ajouter(List<String> elements, long nombre, String singulier, String pluriel) {
        if (nombre <= 0) return;
        elements.add(nombre + " " + (nombre == 1 ? singulier : pluriel));
    }
}

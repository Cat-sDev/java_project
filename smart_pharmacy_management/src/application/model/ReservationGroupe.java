package application.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ReservationGroupe {

    private final Integer idLot;
    private final List<Reservation> lignes;

    public ReservationGroupe(Integer idLot, List<Reservation> lignes) {
        this.idLot = idLot;
        this.lignes = new ArrayList<>(lignes);
    }

    public Integer getIdLot() { return idLot; }

    public String getNumeroReservation() {
        return idLot == null ? "R-?" : String.format("R-%05d", idLot);
    }

    public Timestamp getDateReservation() {
        return lignes.stream()
                .map(Reservation::getDateReservation)
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    public List<Reservation> getLignes() { return lignes; }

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

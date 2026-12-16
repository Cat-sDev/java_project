package application.util;

import application.model.Reservation;
import application.service.ReservationService;

import java.sql.Timestamp;
import java.util.List;

public final class DelaiReservation {

    private static final long MINUTE = 60_000L;

    private DelaiReservation() {}

    public static boolean estActive(String statut) {
        return Reservation.STATUT_EN_ATTENTE.equals(statut)
                || Reservation.STATUT_CONFIRMEE.equals(statut);
    }

    public static long millisecondesRestantes(Timestamp dateReservation) {
        if (dateReservation == null) return 0;
        long expiration = dateReservation.getTime()
                + ReservationService.DELAI_EXPIRATION_HEURES * 60L * MINUTE;
        return expiration - System.currentTimeMillis();
    }

    public static String libelle(Reservation reservation) {
        if (reservation == null || !estActive(reservation.getStatut())) return "—";
        return formater(millisecondesRestantes(reservation.getDateReservation()));
    }

    public static String libelle(List<Reservation> lignes) {
        Reservation active = premiereActive(lignes);
        return active == null ? "—" : libelle(active);
    }

    /**
     * Millisecondes restantes de la première ligne active du lot,
     * ou null si aucune ligne n'est encore en attente ou confirmée.
     */
    public static Long millisecondesRestantesActives(List<Reservation> lignes) {
        Reservation active = premiereActive(lignes);
        return active == null ? null : millisecondesRestantes(active.getDateReservation());
    }

    public static String libelleDepuis(Timestamp dateReservation) {
        return dateReservation == null ? "—" : formater(millisecondesRestantes(dateReservation));
    }

    public static String couleurDepuis(Timestamp dateReservation) {
        return dateReservation == null ? "#6b7280"
                : couleurDelai(millisecondesRestantes(dateReservation));
    }

    public static String couleur(Reservation reservation) {
        return couleur(reservation == null ? null : reservation.getStatut(),
                reservation == null ? null : reservation.getDateReservation());
    }

    public static String couleur(List<Reservation> lignes) {
        Reservation active = premiereActive(lignes);
        return active == null ? "#6b7280" : couleur(active);
    }

    private static String couleur(String statut, Timestamp dateReservation) {
        if (!estActive(statut)) return "#6b7280";
        return couleurDelai(millisecondesRestantes(dateReservation));
    }

    private static String couleurDelai(long millisecondes) {
        if (millisecondes <= 30L * MINUTE) return "#dc2626";
        if (millisecondes <= 60L * MINUTE) return "#d97706";
        return "#047857";
    }

    private static Reservation premiereActive(List<Reservation> lignes) {
        if (lignes == null) return null;
        return lignes.stream()
                .filter(ligne -> estActive(ligne.getStatut()))
                .findFirst()
                .orElse(null);
    }

    public static String formater(long millisecondes) {
        if (millisecondes <= 0) return "Expirée";
        long minutes = (long) Math.ceil(millisecondes / (double) MINUTE);
        if (minutes < 60) return minutes + " min";
        return (minutes / 60) + " h " + String.format("%02d", minutes % 60) + " min";
    }
}

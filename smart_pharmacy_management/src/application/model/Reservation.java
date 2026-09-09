package application.model;

import java.sql.Timestamp;

public class Reservation {

    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    public static final String STATUT_VALIDEE = "VALIDEE";
    public static final String STATUT_ANNULEE = "ANNULEE";

    private int idReservation;
    private int idMedicament;
    private int idClient;
    private Timestamp dateReservation;
    private int quantite;
    private String statut;

    public Reservation() {
    }

    public Reservation(int idMedicament, int idClient, int quantite) {
        this.idMedicament = idMedicament;
        this.idClient = idClient;
        this.quantite = quantite;
        this.statut = STATUT_EN_ATTENTE;
    }

    public int getIdReservation() { return idReservation; }
    public void setIdReservation(int idReservation) { this.idReservation = idReservation; }
    public int getIdMedicament() { return idMedicament; }
    public void setIdMedicament(int idMedicament) { this.idMedicament = idMedicament; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public Timestamp getDateReservation() { return dateReservation; }
    public void setDateReservation(Timestamp dateReservation) { this.dateReservation = dateReservation; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    @Override
    public String toString() {
        return "Reservation{idMedicament=" + idMedicament + ", quantite=" + quantite + ", statut='" + statut + "'}";
    }
}
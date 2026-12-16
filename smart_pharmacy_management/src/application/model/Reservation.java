package application.model;

import java.sql.Timestamp;
import java.util.Locale;
import java.util.Objects;

public class Reservation {

    public static final String STATUT_EN_ATTENTE = "En attente";
    public static final String STATUT_CONFIRMEE = "Confirmée";
    public static final String STATUT_REFUSEE = "Refusée";
    public static final String STATUT_VENDUE = "Vendue";
    public static final String STATUT_ANNULEE = "Annulée";

    private Integer idReservation;
    private Integer idLot;
    private Medicament medicament;
    private Client client;
    private Timestamp dateReservation;
    private int quantite;
    private String statut;
    private Integer idOrdonnance;
    private Double prixUnitaire;
    private Timestamp dateValidation;

    public Reservation() {}

    public Reservation(Medicament medicament, Client client, int quantite) {
        this.medicament = medicament;
        this.client = client;
        this.quantite = quantite;
        this.statut = STATUT_EN_ATTENTE;
    }

    public Integer getIdReservation() { return idReservation; }
    public void setIdReservation(Integer idReservation) { this.idReservation = idReservation; }
    public Integer getIdLot() { return idLot; }
    public void setIdLot(Integer idLot) { this.idLot = idLot; }
    public String getNumeroReservation() {
        return idLot == null ? "R-?" : String.format(Locale.ROOT, "R-%05d", idLot);
    }
    public Medicament getMedicament() { return medicament; }
    public void setMedicament(Medicament medicament) { this.medicament = medicament; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Timestamp getDateReservation() { return dateReservation; }
    public void setDateReservation(Timestamp dateReservation) { this.dateReservation = dateReservation; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Integer getIdOrdonnance() { return idOrdonnance; }
    public void setIdOrdonnance(Integer idOrdonnance) { this.idOrdonnance = idOrdonnance; }
    public Double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public Timestamp getDateValidation() { return dateValidation; }
    public void setDateValidation(Timestamp dateValidation) { this.dateValidation = dateValidation; }

    public double getPrixUnitaireEffectif() {
        if (prixUnitaire != null) return prixUnitaire;
        return medicament == null ? 0 : medicament.getPrixDeVenteMedicament();
    }

    public double getMontant() {
        return quantite * getPrixUnitaireEffectif();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation autre)) return false;
        if (idReservation != null && autre.idReservation != null) {
            return Objects.equals(idReservation, autre.idReservation);
        }
        return Objects.equals(medicament == null ? null : medicament.getIdMedicament(),
                autre.medicament == null ? null : autre.medicament.getIdMedicament())
                && Objects.equals(client == null ? null : client.getIdClient(),
                        autre.client == null ? null : autre.client.getIdClient());
    }

    @Override
    public int hashCode() {
        if (idReservation != null) {
            return Objects.hash(idReservation);
        }
        return Objects.hash(
                medicament == null ? null : medicament.getIdMedicament(),
                client == null ? null : client.getIdClient());
    }
}
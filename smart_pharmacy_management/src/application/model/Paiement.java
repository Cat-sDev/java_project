package application.model;

import java.sql.Timestamp;
import java.util.Locale;

public class Paiement {

    public static final String MOYEN_WAVE = "WAVE";
    public static final String MOYEN_ORANGE_MONEY = "ORANGE_MONEY";
    public static final String MOYEN_CASH = "CASH";

    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    public static final String STATUT_CONFIRME = "CONFIRME";
    public static final String STATUT_ECHOUE = "ECHOUE";
    public static final String STATUT_ANNULE = "ANNULE";
    public static final String STATUT_EXPIRE = "EXPIRE";

    private Integer idPaiement;
    private Integer idLot;
    private Integer idClient;
    private String numeroFacture;
    private double montant;
    private String moyen;
    private String statut;
    private String reference;
    private Timestamp dateCreation;
    private Timestamp dateExpiration;
    private Timestamp dateConfirmation;
    private Integer idPharmacien;
    private Integer idVente;

    public Integer getIdPaiement() { return idPaiement; }
    public void setIdPaiement(Integer idPaiement) { this.idPaiement = idPaiement; }
    public Integer getIdLot() { return idLot; }
    public void setIdLot(Integer idLot) { this.idLot = idLot; }
    public Integer getIdClient() { return idClient; }
    public void setIdClient(Integer idClient) { this.idClient = idClient; }
    public String getNumeroFacture() { return numeroFacture; }
    public void setNumeroFacture(String numeroFacture) { this.numeroFacture = numeroFacture; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public String getMoyen() { return moyen; }
    public void setMoyen(String moyen) { this.moyen = moyen; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }
    public Timestamp getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(Timestamp dateExpiration) { this.dateExpiration = dateExpiration; }
    public Timestamp getDateConfirmation() { return dateConfirmation; }
    public void setDateConfirmation(Timestamp dateConfirmation) { this.dateConfirmation = dateConfirmation; }
    public Integer getIdPharmacien() { return idPharmacien; }
    public void setIdPharmacien(Integer idPharmacien) { this.idPharmacien = idPharmacien; }
    public Integer getIdVente() { return idVente; }
    public void setIdVente(Integer idVente) { this.idVente = idVente; }

    public boolean estConfirme() {
        return STATUT_CONFIRME.equals(statut);
    }

    public boolean estEnAttente() {
        return STATUT_EN_ATTENTE.equals(statut);
    }

    public String getNumeroReservation() {
        return idLot == null ? "R-?" : String.format(Locale.ROOT, "R-%05d", idLot);
    }

    public String getLibelleMoyen() {
        return switch (moyen == null ? "" : moyen) {
            case MOYEN_WAVE -> "Wave";
            case MOYEN_ORANGE_MONEY -> "Orange Money";
            case MOYEN_CASH -> "Espèces";
            default -> moyen == null ? "" : moyen;
        };
    }

    public String getLibelleStatut() {
        return switch (statut == null ? "" : statut) {
            case STATUT_CONFIRME -> "Payé";
            case STATUT_EN_ATTENTE -> "En attente";
            case STATUT_ECHOUE -> "Échoué";
            case STATUT_ANNULE -> "Annulé";
            case STATUT_EXPIRE -> "Expiré";
            default -> statut == null ? "" : statut;
        };
    }
}

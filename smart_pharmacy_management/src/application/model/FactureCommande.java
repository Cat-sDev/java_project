package application.model;

import java.sql.Timestamp;
import java.util.List;
import java.util.Locale;

public class FactureCommande {

    private final Integer idLot;
    private final String numero;
    private final Timestamp date;
    private final String client;
    private final String pharmacien;
    private final double montantTotal;
    private final List<Ligne> lignes;
    private final boolean partielle;
    private final boolean payee;
    private final String moyenPaiement;
    private final String noteLigne1;
    private final String noteLigne2;

    public FactureCommande(Integer idLot, String numero, Timestamp date,
                           String client, String pharmacien, double montantTotal,
                           List<Ligne> lignes, boolean partielle,
                           boolean payee, String moyenPaiement,
                           String noteLigne1, String noteLigne2) {
        this.idLot = idLot;
        this.numero = numero;
        this.date = date;
        this.client = client;
        this.pharmacien = pharmacien;
        this.montantTotal = montantTotal;
        this.lignes = List.copyOf(lignes);
        this.partielle = partielle;
        this.payee = payee;
        this.moyenPaiement = moyenPaiement;
        this.noteLigne1 = noteLigne1;
        this.noteLigne2 = noteLigne2;
    }

    public Integer getIdLot() { return idLot; }
    public String getNumero() { return numero; }
    public String getNumeroLot() {
        return idLot == null ? "R-?" : String.format(Locale.ROOT, "R-%05d", idLot);
    }
    public Timestamp getDate() { return date; }
    public String getClient() { return client; }
    public String getPharmacien() { return pharmacien; }
    public double getMontantTotal() { return montantTotal; }
    public List<Ligne> getLignes() { return lignes; }
    public boolean isPartielle() { return partielle; }
    public boolean isPayee() { return payee; }
    public String getStatutPaiement() { return payee ? "PAYÉE" : "À PAYER"; }
    public String getMoyenPaiement() { return moyenPaiement; }
    public String getNoteLigne1() { return noteLigne1; }
    public String getNoteLigne2() { return noteLigne2; }

    public static final class Ligne {

        private final String medicament;
        private final int quantite;
        private final double prixUnitaire;
        private final double montant;

        public Ligne(String medicament, int quantite, double prixUnitaire, double montant) {
            this.medicament = medicament;
            this.quantite = quantite;
            this.prixUnitaire = prixUnitaire;
            this.montant = montant;
        }

        public String getMedicament() { return medicament; }
        public int getQuantite() { return quantite; }
        public double getPrixUnitaire() { return prixUnitaire; }
        public double getMontant() { return montant; }
    }
}

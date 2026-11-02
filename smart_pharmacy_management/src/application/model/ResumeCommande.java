package application.model;

import java.sql.Timestamp;
import java.util.Locale;

public class ResumeCommande {

    private final int idLot;
    private final Timestamp date;
    private final Client client;
    private final int nombreLignes;
    private final int nombreArticles;
    private final int lignesEnAttente;
    private final int lignesConfirmees;
    private final int lignesVendues;
    private final int lignesRefusees;
    private final int lignesAnnulees;
    private final double montantEnAttente;
    private final double montantConfirme;
    private final double montantVendu;
    private final double montantRefuse;
    private final double montantAnnule;

    public ResumeCommande(int idLot, Timestamp date, Client client,
                          int nombreLignes, int nombreArticles,
                          int lignesEnAttente, int lignesConfirmees, int lignesVendues,
                          int lignesRefusees, int lignesAnnulees,
                          double montantEnAttente, double montantConfirme, double montantVendu,
                          double montantRefuse, double montantAnnule) {
        this.idLot = idLot;
        this.date = date;
        this.client = client;
        this.nombreLignes = nombreLignes;
        this.nombreArticles = nombreArticles;
        this.lignesEnAttente = lignesEnAttente;
        this.lignesConfirmees = lignesConfirmees;
        this.lignesVendues = lignesVendues;
        this.lignesRefusees = lignesRefusees;
        this.lignesAnnulees = lignesAnnulees;
        this.montantEnAttente = montantEnAttente;
        this.montantConfirme = montantConfirme;
        this.montantVendu = montantVendu;
        this.montantRefuse = montantRefuse;
        this.montantAnnule = montantAnnule;
    }

    public int getIdLot() { return idLot; }
    public String getNumero() { return String.format(Locale.ROOT, "R-%05d", idLot); }
    public Timestamp getDate() { return date; }
    public Client getClient() { return client; }
    public int getNombreLignes() { return nombreLignes; }
    public int getNombreArticles() { return nombreArticles; }
    public int getLignesEnAttente() { return lignesEnAttente; }
    public int getLignesConfirmees() { return lignesConfirmees; }
    public int getLignesVendues() { return lignesVendues; }
    public int getLignesRefusees() { return lignesRefusees; }
    public int getLignesAnnulees() { return lignesAnnulees; }
    public double getMontantEnAttente() { return montantEnAttente; }
    public double getMontantConfirme() { return montantConfirme; }
    public double getMontantVendu() { return montantVendu; }
    public double getMontantRefuse() { return montantRefuse; }
    public double getMontantAnnule() { return montantAnnule; }
    public double getMontantRefuseOuAnnule() { return montantRefuse + montantAnnule; }

    public boolean estEnAttente() {
        return lignesEnAttente > 0;
    }

    public boolean estAEncaisser() {
        return lignesEnAttente == 0 && lignesConfirmees > 0;
    }

    public boolean estRefuseeOuAnnulee() {
        return lignesEnAttente == 0 && lignesConfirmees == 0
                && (lignesRefusees > 0 || lignesAnnulees > 0);
    }

    public boolean estVendue() {
        return lignesEnAttente == 0 && lignesConfirmees == 0 && lignesVendues > 0;
    }

    public String getStatutAffiche() {
        if (lignesEnAttente > 0) {
            return lignesEnAttente == nombreLignes ? "En attente" : "Partielle";
        }
        if (lignesConfirmees > 0) {
            return lignesConfirmees == nombreLignes ? "Confirmée" : "Partielle";
        }
        boolean vendue = lignesVendues > 0;
        boolean refusee = lignesRefusees > 0;
        boolean annulee = lignesAnnulees > 0;
        if (vendue && !refusee && !annulee) return "Vendue";
        if (!vendue && refusee && !annulee) return "Refusée";
        if (!vendue && !refusee && annulee) return "Annulée";
        if (vendue && refusee && !annulee) return "Vendue / refusée";
        if (vendue && !refusee && annulee) return "Vendue / annulée";
        if (!vendue && refusee && annulee) return "Refusée / annulée";
        if (vendue && refusee && annulee) return "Mixte";
        return "Clôturée";
    }
}

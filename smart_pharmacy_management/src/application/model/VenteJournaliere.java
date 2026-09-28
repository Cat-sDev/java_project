package application.model;

import java.time.LocalDate;

/**
 * Agrégat de ventes pour une journée, utilisé par le graphique du dashboard.
 * Les journées sans vente sont absentes du résultat SQL : c'est au service
 * de les compléter pour obtenir une série continue.
 */
public class VenteJournaliere {

    private final LocalDate jour;
    private final int nombreVentes;
    private final double chiffreAffaires;

    public VenteJournaliere(LocalDate jour, int nombreVentes, double chiffreAffaires) {
        this.jour = jour;
        this.nombreVentes = nombreVentes;
        this.chiffreAffaires = chiffreAffaires;
    }

    public LocalDate getJour() { return jour; }
    public int getNombreVentes() { return nombreVentes; }
    public double getChiffreAffaires() { return chiffreAffaires; }

    @Override
    public String toString() {
        return "VenteJournaliere{" + jour + "=" + nombreVentes + " vente(s), CA=" + chiffreAffaires + "}";
    }
}

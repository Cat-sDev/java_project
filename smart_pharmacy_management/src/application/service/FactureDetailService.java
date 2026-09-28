package application.service;

import application.model.DetailVente;
import application.model.Facture;
import application.model.Vente;

import java.util.List;

/**
 * Vue agrégée pour l'écran Factures : la ligne FACTURE, la VENTE correspondante
 * (client, pharmacien, montant) et le détail des médicaments vendus.
 * Objet de lecture uniquement, jamais persisté tel quel.
 */
public class FactureDetailService {

    private final Facture facture;
    private final Vente vente;
    private final List<DetailVente> lignes;

    public FactureDetailService(Facture facture, Vente vente, List<DetailVente> lignes) {
        this.facture = facture;
        this.vente = vente;
        this.lignes = lignes;
    }

    public Facture getFacture() { return facture; }
    public Vente getVente() { return vente; }
    public List<DetailVente> getLignes() { return lignes; }
}
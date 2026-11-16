package application.dao.impl;

import application.model.CategorieVente;
import application.model.LigneStock;
import application.model.ProduitVendu;
import application.model.RepartitionVente;
import application.model.ResumeVentes;
import application.model.VenteJournaliere;

import java.time.LocalDate;
import java.util.List;

public interface StatistiqueDAO {

    double chiffreAffairesDuJour(LocalDate jour);

    int nombreVentesDuJour(LocalDate jour);

    int nombreClients();

    /**
     * Clients ayant effectué au moins une vente. C'est ce chiffre qui correspond
     * à l'indicateur « clients actifs » : COUNT(*) sur CLIENT compterait tous les
     * comptes enregistrés, y compris ceux qui n'ont jamais acheté.
     */
    int nombreClientsAcheteurs();

    /**
     * Agrège les ventes par jour sur une fenêtre de nombreJours jours qui se
     * termine aujourd'hui. Les journées sans vente n'apparaissent pas dans le
     * résultat : à l'appelant de compléter la série.
     */
    List<VenteJournaliere> ventesParJour(int nombreJours);

    /**
     * Agrège les ventes par jour sur la fenêtre semi-ouverte [debut, finExcl).
     */
    List<VenteJournaliere> ventesParJour(LocalDate debut, LocalDate finExcl);

    /**
     * CA, nombre de ventes et coût d'achat des marchandises vendues sur
     * [debut, finExcl). Le coût utilise le PRIXACHAT actuel du catalogue.
     */
    ResumeVentes resumeVentes(LocalDate debut, LocalDate finExcl);

    /**
     * Nombre de ventes et CA par heure de la journée sur [debut, finExcl).
     */
    List<RepartitionVente> ventesParHeure(LocalDate debut, LocalDate finExcl);

    /**
     * Nombre de ventes et CA par jour de la semaine sur [debut, finExcl).
     * Clé 0 = lundi, 6 = dimanche.
     */
    List<RepartitionVente> ventesParJourSemaine(LocalDate debut, LocalDate finExcl);

    /**
     * Somme des MONTANTTOTAL sur la fenêtre semi-ouverte [debut, finExcl).
     */
    double chiffreAffaires(LocalDate debut, LocalDate finExcl);

    /**
     * Nombre de ventes sur la fenêtre semi-ouverte [debut, finExcl).
     */
    int nombreVentes(LocalDate debut, LocalDate finExcl);

    /**
     * Classement des médicaments par quantité vendue décroissante.
     * debut/finExcl nuls = toutes périodes. Un médicament jamais vendu ne
     * figure pas dans ce classement (jointure interne sur les ventes).
     */
    List<ProduitVendu> topMedicaments(int limite, LocalDate debut, LocalDate finExcl);

    /**
     * Classement par quantité vendue croissante, médicaments jamais vendus
     * inclus (à zéro) : jointure depuis MEDICAMENT en LEFT JOIN.
     * debut/finExcl nuls = toutes périodes.
     */
    List<ProduitVendu> produitsLesMoinsVendus(int limite, LocalDate debut, LocalDate finExcl);

    /**
     * CA et quantité par catégorie de médicament, CA décroissant.
     * debut/finExcl nuls = toutes périodes.
     */
    List<CategorieVente> ventesParCategorie(LocalDate debut, LocalDate finExcl);

    /**
     * Stock courant avec le seuil, la date de péremption et les prix du
     * médicament, pour l'analyse des alertes.
     */
    List<LigneStock> listerStock();
}
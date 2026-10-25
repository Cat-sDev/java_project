package application.service;

import application.dao.StatistiqueDAOImp;
import application.dao.impl.StatistiqueDAO;
import application.model.CategorieVente;
import application.model.ProduitVendu;
import application.model.VenteJournaliere;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatistiqueService {

    private final StatistiqueDAO statistiqueDAO = new StatistiqueDAOImp();

    public double chiffreAffairesDuJour() {
        return statistiqueDAO.chiffreAffairesDuJour(LocalDate.now());
    }

    public int nombreVentesDuJour() {
        return statistiqueDAO.nombreVentesDuJour(LocalDate.now());
    }

    public double chiffreAffairesSemaine() {
        LocalDate debut = debutSemaine();
        return statistiqueDAO.chiffreAffaires(debut, debut.plusDays(7));
    }

    public double chiffreAffairesMois() {
        LocalDate debut = debutMois();
        return statistiqueDAO.chiffreAffaires(debut, debut.plusMonths(1));
    }

    public int nombreVentesSemaine() {
        LocalDate debut = debutSemaine();
        return statistiqueDAO.nombreVentes(debut, debut.plusDays(7));
    }

    public int nombreVentesMois() {
        LocalDate debut = debutMois();
        return statistiqueDAO.nombreVentes(debut, debut.plusMonths(1));
    }

    /**
     * Mois calendaire : du 1er du mois courant au 1er du mois suivant.
     */
    private LocalDate debutMois() {
        return LocalDate.now().withDayOfMonth(1);
    }

    /**
     * Semaine civile : du lundi au dimanche qui précède directement
     * aujourd'hui (previousOrSame), borne fin exclusive = +7 jours.
     */
    private LocalDate debutSemaine() {
        return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public int nombreClients() {
        return statistiqueDAO.nombreClients();
    }

    /**
     * Clients ayant déjà acheté : indicateur « clients actifs » du tableau de bord.
     */
    public int nombreClientsActifs() {
        return statistiqueDAO.nombreClientsAcheteurs();
    }

    /**
     * Série continue des N derniers jours, jour sans vente compris.
     * Un GROUP BY ne renvoie que les jours qui ont des ventes : sans ce
     * complément, le graphique sauterait les journées vides au lieu de
     * les afficher à zéro.
     */
    public List<VenteJournaliere> evolutionVentes(int nombreJours) {
        Map<LocalDate, VenteJournaliere> parJour = new HashMap<>();
        for (VenteJournaliere v : statistiqueDAO.ventesParJour(nombreJours)) {
            parJour.put(v.getJour(), v);
        }

        List<VenteJournaliere> serie = new ArrayList<>(nombreJours);
        for (int i = nombreJours - 1; i >= 0; i--) {
            LocalDate jour = LocalDate.now().minusDays(i);
            serie.add(parJour.getOrDefault(jour, new VenteJournaliere(jour, 0, 0d)));
        }
        return serie;
    }

    public List<ProduitVendu> topProduitsVendus(int limite) {
        return statistiqueDAO.topMedicaments(limite, null, null);
    }

    /**
     * Classement limité aux derniersJours jours (7 ou 30).
     */
    public List<ProduitVendu> topProduitsVendus(int limite, int derniersJours) {
        LocalDate debut = LocalDate.now().minusDays(derniersJours - 1L);
        return statistiqueDAO.topMedicaments(limite, debut, LocalDate.now().plusDays(1));
    }

    public List<ProduitVendu> produitsLesMoinsVendus(int limite) {
        return statistiqueDAO.produitsLesMoinsVendus(limite, null, null);
    }

    public List<CategorieVente> ventesParCategorie() {
        return statistiqueDAO.ventesParCategorie(null, null);
    }
}

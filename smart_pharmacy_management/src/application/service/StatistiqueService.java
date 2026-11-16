package application.service;

import application.dao.StatistiqueDAOImp;
import application.dao.impl.StatistiqueDAO;
import application.model.CategorieVente;
import application.model.IndicateursVentes;
import application.model.LigneStock;
import application.model.PeriodeStatistique;
import application.model.ProduitAlerte;
import application.model.ProduitVendu;
import application.model.RepartitionVente;
import application.model.ResumeStock;
import application.model.ResumeVentes;
import application.model.VenteJournaliere;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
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

    public int nombreVentes(int derniersJours) {
        return statistiqueDAO.nombreVentes(debutPeriode(derniersJours), finPeriode());
    }

    public double chiffreAffaires(int derniersJours) {
        return statistiqueDAO.chiffreAffaires(debutPeriode(derniersJours), finPeriode());
    }

    private LocalDate debutPeriode(int derniersJours) {
        return LocalDate.now().minusDays(derniersJours - 1L);
    }

    private LocalDate finPeriode() {
        return LocalDate.now().plusDays(1);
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
        LocalDate finExcl = LocalDate.now().plusDays(1);
        return evolutionVentes(new PeriodeStatistique(finExcl.minusDays(nombreJours), finExcl));
    }

    public List<VenteJournaliere> evolutionVentes(PeriodeStatistique periode) {
        Map<LocalDate, VenteJournaliere> parJour = new HashMap<>();
        for (VenteJournaliere v : statistiqueDAO.ventesParJour(periode.debut(), periode.finExcl())) {
            parJour.put(v.getJour(), v);
        }

        List<VenteJournaliere> serie = new ArrayList<>(periode.nombreJours());
        LocalDate jour = periode.debut();
        while (jour.isBefore(periode.finExcl())) {
            serie.add(parJour.getOrDefault(jour, new VenteJournaliere(jour, 0, 0d)));
            jour = jour.plusDays(1);
        }
        return serie;
    }

    public IndicateursVentes indicateurs(PeriodeStatistique periode) {
        ResumeVentes resume = statistiqueDAO.resumeVentes(periode.debut(), periode.finExcl());
        double panierMoyen = resume.nombreVentes() == 0
                ? 0d
                : resume.chiffreAffaires() / resume.nombreVentes();
        double marge = resume.chiffreAffaires() - resume.coutMarchandises();
        double tauxMarge = resume.chiffreAffaires() == 0
                ? 0d
                : marge / resume.chiffreAffaires() * 100d;
        return new IndicateursVentes(
                resume.chiffreAffaires(), resume.nombreVentes(), panierMoyen, marge, tauxMarge);
    }

    /**
     * Complète les 24 heures de la journée pour que le graphique ne saute
     * pas les créneaux sans vente.
     */
    public List<RepartitionVente> ventesParHeure(PeriodeStatistique periode) {
        Map<Integer, RepartitionVente> parHeure = new HashMap<>();
        for (RepartitionVente r : statistiqueDAO.ventesParHeure(periode.debut(), periode.finExcl())) {
            parHeure.put(r.cle(), r);
        }
        List<RepartitionVente> serie = new ArrayList<>(24);
        for (int heure = 0; heure < 24; heure++) {
            serie.add(parHeure.getOrDefault(heure,
                    new RepartitionVente(heure, String.format("%02dh", heure), 0, 0d)));
        }
        return serie;
    }

    /**
     * Complète les 7 jours de la semaine, lundi (0) à dimanche (6).
     */
    public List<RepartitionVente> ventesParJourSemaine(PeriodeStatistique periode) {
        Map<Integer, RepartitionVente> parJour = new HashMap<>();
        for (RepartitionVente r : statistiqueDAO.ventesParJourSemaine(periode.debut(), periode.finExcl())) {
            parJour.put(r.cle(), r);
        }
        String[] jours = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
        List<RepartitionVente> serie = new ArrayList<>(7);
        for (int jour = 0; jour < jours.length; jour++) {
            serie.add(parJour.getOrDefault(jour,
                    new RepartitionVente(jour, jours[jour], 0, 0d)));
        }
        return serie;
    }

    public ResumeStock resumeStock() {
        List<LigneStock> lignes = statistiqueDAO.listerStock();
        LocalDate aujourdHui = LocalDate.now();

        double valeurAchat = 0d;
        double valeurVente = 0d;
        int ruptures = 0;
        int stockFaible = 0;
        int perimes = 0;
        int expirations30 = 0;
        int expirations60 = 0;
        int expirations90 = 0;
        double valeurPerimes = 0d;
        double valeurExpirations30 = 0d;
        List<ProduitAlerte> alertes = new ArrayList<>();

        for (LigneStock ligne : lignes) {
            valeurAchat += ligne.quantite() * ligne.prixAchat();
            valeurVente += ligne.quantite() * ligne.prixVente();

            Integer joursRestants = ligne.expiration() == null
                    ? null
                    : (int) ChronoUnit.DAYS.between(aujourdHui, ligne.expiration());

            boolean enRupture = ligne.quantite() == 0;
            boolean faible = ligne.quantite() > 0 && ligne.quantite() <= ligne.seuil();
            boolean perime = ligne.quantite() > 0 && joursRestants != null && joursRestants < 0;
            boolean expire30 = ligne.quantite() > 0 && joursRestants != null
                    && joursRestants >= 0 && joursRestants <= 30;
            boolean expire60 = ligne.quantite() > 0 && joursRestants != null
                    && joursRestants >= 0 && joursRestants <= 60;
            boolean expire90 = ligne.quantite() > 0 && joursRestants != null
                    && joursRestants >= 0 && joursRestants <= 90;

            if (enRupture) ruptures++;
            if (faible) stockFaible++;
            if (perime) {
                perimes++;
                valeurPerimes += ligne.quantite() * ligne.prixAchat();
            }
            if (expire30) {
                expirations30++;
                valeurExpirations30 += ligne.quantite() * ligne.prixAchat();
            }
            if (expire60) expirations60++;
            if (expire90) expirations90++;

            String statut = statutAlerte(enRupture, perime, expire30, expire90, faible);
            if (statut != null) {
                alertes.add(new ProduitAlerte(
                        ligne.nom(), ligne.quantite(), ligne.seuil(), ligne.expiration(),
                        joursRestants, ligne.quantite() * ligne.prixAchat(), statut));
            }
        }

        alertes.sort(Comparator
                .comparingInt((ProduitAlerte a) -> rangStatut(a.statut()))
                .thenComparing(a -> a.joursRestants() == null ? Integer.MAX_VALUE : a.joursRestants())
                .thenComparing(ProduitAlerte::nom, String.CASE_INSENSITIVE_ORDER));

        return new ResumeStock(
                valeurAchat, valeurVente, lignes.size(), ruptures, stockFaible,
                perimes, expirations30, expirations60, expirations90,
                valeurPerimes, valeurExpirations30, List.copyOf(alertes));
    }

    private String statutAlerte(boolean enRupture, boolean perime,
                                boolean expire30, boolean expire90, boolean faible) {
        if (enRupture) return "Rupture";
        if (perime) return "Périmé";
        if (expire30) return "Expire < 30 j";
        if (expire90) return "Expire < 90 j";
        if (faible) return "Stock faible";
        return null;
    }

    private int rangStatut(String statut) {
        return switch (statut) {
            case "Rupture" -> 0;
            case "Périmé" -> 1;
            case "Expire < 30 j" -> 2;
            case "Expire < 90 j" -> 3;
            case "Stock faible" -> 4;
            default -> 5;
        };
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

    public List<ProduitVendu> topProduitsVendus(int limite, PeriodeStatistique periode) {
        return statistiqueDAO.topMedicaments(limite, periode.debut(), periode.finExcl());
    }

    public List<ProduitVendu> produitsLesMoinsVendus(int limite) {
        return statistiqueDAO.produitsLesMoinsVendus(limite, null, null);
    }

    public List<ProduitVendu> produitsLesMoinsVendus(int limite, PeriodeStatistique periode) {
        return statistiqueDAO.produitsLesMoinsVendus(limite, periode.debut(), periode.finExcl());
    }

    public List<CategorieVente> ventesParCategorie() {
        return statistiqueDAO.ventesParCategorie(null, null);
    }

    public List<CategorieVente> ventesParCategorie(int derniersJours) {
        return statistiqueDAO.ventesParCategorie(debutPeriode(derniersJours), finPeriode());
    }

    public List<CategorieVente> ventesParCategorie(PeriodeStatistique periode) {
        return statistiqueDAO.ventesParCategorie(periode.debut(), periode.finExcl());
    }
}

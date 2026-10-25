package application.service;

import application.model.Medicament;
import application.model.Stock;

import java.util.List;

/**
 * Source unique de vérité sur les alertes du tableau de bord.
 *
 * <p>Le tableau de bord et la page Stock consomment tous deux ce résumé :
 * chaque type d'alerte est donc compté et affiché de la même façon.
 */
public class AlerteService {

    /**
     * Gravité globale des alertes, du plus grave au plus calme.
     */
    public enum Gravite {
        AUCUNE, ATTENTION, CRITIQUE
    }

    /**
     * Alertes regroupées par type.
     *
     * <p>Les produits périmés et les expirations proches sont deux listes
     * disjointes (trouverExpirationProcheValide() exclut les produits déjà
     * périmés) : un produit n'est donc jamais compté deux fois.
     */
    public record Resume(List<Stock> ruptures, List<Stock> stockFaible,
                         List<Medicament> expires, List<Medicament> expirationProche) {

        public int totalRuptures() {
            return ruptures.size();
        }

        public int totalStockFaible() {
            return stockFaible.size();
        }

        public int totalExpires() {
            return expires.size();
        }

        public int totalExpirationProche() {
            return expirationProche.size();
        }

        public int total() {
            return totalRuptures() + totalStockFaible() + totalExpires() + totalExpirationProche();
        }

        /**
         * Une rupture ou un produit périmé est critique ; un stock faible ou une
         * expiration proche relève de la simple attention.
         */
        public Gravite gravite() {
            if (totalRuptures() > 0 || totalExpires() > 0) {
                return Gravite.CRITIQUE;
            }
            return total() > 0 ? Gravite.ATTENTION : Gravite.AUCUNE;
        }
    }

    private final StockService stockService = new StockService();
    private final MedicamentService medicamentService = new MedicamentService();

    /**
     * Charge une seule fois les quatre familles d'alertes : les compteurs et
     * la liste détaillée proviennent des mêmes données, sans requête en double.
     */
    public Resume resume() {
        return new Resume(
                stockService.trouverEnRupture(),
                stockService.trouverStockFaible(),
                medicamentService.trouverExpires(),
                medicamentService.trouverExpirationProcheValide());
    }

    /**
     * Résumé lisible, utilisé par les bandeaux d'alerte.
     */
    public String resumeAlertes() {
        Resume resume = resume();
        if (resume.total() == 0) {
            return "Aucune alerte pour le moment.";
        }
        return resume.totalRuptures() + " en rupture, "
                + resume.totalStockFaible() + " en stock faible, "
                + resume.totalExpires() + " périmé(s), "
                + resume.totalExpirationProche() + " proche(s) de l'expiration.";
    }

    public List<String> genererAlertesStock() {
        Resume resume = resume();
        return java.util.stream.Stream.concat(
                resume.ruptures().stream().map(s ->
                        s.getMedicament().getNomMedicament() + " : produit indisponible."),
                resume.stockFaible().stream().map(s ->
                        "Attention : le stock de " + s.getMedicament().getNomMedicament()
                                + " est presque épuisé (" + s.getQuantiteStockDisponible() + " restant(s)).")
        ).toList();
    }

    public List<String> genererAlertesExpiration() {
        Resume resume = resume();
        return java.util.stream.Stream.concat(
                resume.expires().stream().map(m ->
                        "Attention : " + m.getNomMedicament() + " est périmé."),
                resume.expirationProche().stream().map(m ->
                        "Attention : " + m.getNomMedicament() + " expire le "
                                + m.getDateDExpirationMedicament() + ".")
        ).toList();
    }
}

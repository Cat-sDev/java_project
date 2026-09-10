package application.service;

import application.model.Medicament;
import application.model.Stock;

import java.util.List;
import java.util.stream.Collectors;

public class AlerteService {

    private final StockService stockService = new StockService();
    private final MedicamentService medicamentService = new MedicamentService();

    public List<String> genererAlertesStock() {
        List<Stock> enRupture = stockService.trouverEnRupture();
        List<Stock> stockFaible = stockService.trouverStockFaible();

        return java.util.stream.Stream.concat(
                enRupture.stream().map(s ->
                        s.getMedicament().getNomMedicament() + " : produit indisponible."),
                stockFaible.stream().map(s ->
                        "Attention : le stock de " + s.getMedicament().getNomMedicament()
                                + " est presque épuisé (" + s.getQuantiteStockDisponible() + " restant(s)).")
        ).collect(Collectors.toList());
    }

    public List<String> genererAlertesExpiration() {
        List<Medicament> proches = medicamentService.trouverExpirationProche();
        return proches.stream()
                .map(m -> "Attention : " + m.getNomMedicament() + " expire le "
                        + m.getDateDExpirationMedicament() + ".")
                .collect(Collectors.toList());
    }

    // Résumé combiné, pour le bandeau d'alerte (utilisé par stock.fxml / dashboard.fxml).
    public String resumeAlertes() {
        int rupture = stockService.trouverEnRupture().size();
        int faible = stockService.trouverStockFaible().size();
        int expiration = medicamentService.trouverExpirationProche().size();

        if (rupture == 0 && faible == 0 && expiration == 0) {
            return "Aucune alerte pour le moment.";
        }
        return rupture + " médicament(s) en rupture, " + faible + " en stock faible, "
                + expiration + " proche(s) de l'expiration.";
    }
}
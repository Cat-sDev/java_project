package application.controller;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatistiqueExportTest {

    @Test
    void messageListeLesBlocsEnEchecEtDemandeConfirmation() {
        String message = StatistiqueController.messageBlocsEnEchec(
                List.of("Stock et alertes de stock", "Ventes par heure"));
        assertTrue(message.contains("- Stock et alertes de stock"));
        assertTrue(message.contains("- Ventes par heure"));
        assertTrue(message.contains("fichier incomplet"));
    }

    @Test
    void montantCsvUtiliseLaVirguleFrancaise() {
        assertEquals("1234,50", StatistiqueController.montantCsv(1234.5));
        assertEquals("18,00", StatistiqueController.montantCsv(18.0));
    }
}

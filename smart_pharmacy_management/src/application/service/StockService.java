package application.service;

import application.dao.StockDAOImp;
import application.dao.impl.StockDAO;
import application.exception.DAOException;
import application.model.Medicament;
import application.model.Mouvement;
import application.model.Stock;

import java.sql.Date;
import java.util.List;
import java.util.Map;

public class StockService {

    private final StockDAO stockDAO = new StockDAOImp();
    private final MedicamentService medicamentService = new MedicamentService();
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    public void creerStockInitial(Medicament medicament, int quantiteInitiale) {
        if (quantiteInitiale < 0) {
            throw new DAOException("La quantité initiale ne peut pas être négative.");
        }
        stockDAO.creerStockInitial(medicament, quantiteInitiale);
        journalActiviteService.enregistrer("Stock initial créé pour \"" + medicament.getNomMedicament()
                + "\" (" + quantiteInitiale + " unité(s))");
    }

    public void enregistrerEntree(Integer idMedicament, int quantite) {
        validerQuantite(quantite);
        stockDAO.enregistrerEntree(idMedicament, quantite);
        journalActiviteService.enregistrer(nomDuMedicament(idMedicament)
                + " : entrée de stock de " + quantite + " unité(s)");
    }

    public void enregistrerSortie(Integer idMedicament, int quantite) {
        validerQuantite(quantite);
        stockDAO.enregistrerSortie(idMedicament, quantite);
        journalActiviteService.enregistrer(nomDuMedicament(idMedicament)
                + " : sortie de stock de " + quantite + " unité(s)");
    }

    // Sortie de tout le stock restant pour destruction de produits périmés.
    // Volontairement en dehors du circuit de vente : la vérification d'expiration
    // ne doit jamais empêcher de solder un lot périmé.
    public void enregistrerSortiePourPeremption(Integer idMedicament) {
        stockDAO.enregistrerSortiePourPeremption(idMedicament);
        journalActiviteService.enregistrer(nomDuMedicament(idMedicament)
                + " : sortie pour péremption (destruction du stock restant)");
    }

    private String nomDuMedicament(Integer idMedicament) {
        Medicament medicament = medicamentService.trouverParId(idMedicament);
        return medicament != null ? "\"" + medicament.getNomMedicament() + "\"" : "médicament #" + idMedicament;
    }

    public Stock trouverParMedicament(Integer idMedicament) {
        return stockDAO.trouverParMedicament(idMedicament);
    }

    public List<Stock> trouverTous() {
        return stockDAO.trouverTous();
    }

    public List<Stock> trouverStockFaible() {
        return stockDAO.trouverStockFaible();
    }

    public List<Stock> trouverEnRupture() {
        return stockDAO.trouverEnRupture();
    }

    public List<Mouvement> trouverHistoriqueMouvements(Integer idStock) {
        return stockDAO.trouverHistoriqueMouvements(idStock);
    }

    public Map<Integer, Date> trouverDernieresDatesMouvements() {
        return stockDAO.trouverDernieresDatesMouvements();
    }

    // Utile pour la colonne "Statut" du tableau de bord/stock (section 4.5, 6).
    public String niveauStock(Stock stock) {
        int quantite = stock.getQuantiteStockDisponible();
        int seuil = stock.getMedicament().getSeuilMinimalMedicament();
        if (quantite == 0) return "Rupture";
        if (quantite <= seuil) return "Stock faible";
        return "Disponible";
    }

    private void validerQuantite(int quantite) {
        if (quantite <= 0) {
            throw new DAOException("La quantité doit être supérieure à 0.");
        }
    }
}
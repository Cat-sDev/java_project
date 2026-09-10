package application.service;

import application.dao.StockDAOImp;
import application.dao.impl.StockDAO;
import application.exception.DAOException;
import application.model.Medicament;
import application.model.Mouvement;
import application.model.Stock;

import java.util.List;

public class StockService {

    private final StockDAO stockDAO = new StockDAOImp();

    public void creerStockInitial(Medicament medicament, int quantiteInitiale) {
        if (quantiteInitiale < 0) {
            throw new DAOException("La quantité initiale ne peut pas être négative.");
        }
        stockDAO.creerStockInitial(medicament, quantiteInitiale);
    }

    public void enregistrerEntree(Integer idMedicament, int quantite) {
        validerQuantite(quantite);
        stockDAO.enregistrerEntree(idMedicament, quantite);
    }

    public void enregistrerSortie(Integer idMedicament, int quantite) {
        validerQuantite(quantite);
        stockDAO.enregistrerSortie(idMedicament, quantite);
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

    // Utile pour la colonne "Statut" du tableau de bord/stock (section 4.5, 6).
    public String niveauStock(Stock stock) {
        int quantite = stock.getQuantiteStockDisponible();
        int seuil = stock.getMedicament().getSeuilMinimalMedicament();
        if (quantite == 0) return "🔴 Rupture";
        if (quantite <= seuil) return "🟠 Stock faible";
        return "🟢 Disponible";
    }

    private void validerQuantite(int quantite) {
        if (quantite <= 0) {
            throw new DAOException("La quantité doit être supérieure à 0.");
        }
    }
}
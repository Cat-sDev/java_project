package application.dao.impl;

import application.model.Medicament;
import application.model.Mouvement;
import application.model.Stock;

import java.util.List;

public interface StockDAO {

    void creerStockInitial(Medicament medicament, int quantiteInitiale);

    void enregistrerEntree(Integer idMedicament, int quantite);

    void enregistrerSortie(Integer idMedicament, int quantite);

    Stock trouverParMedicament(Integer idMedicament);

    List<Stock> trouverTous();

    List<Stock> trouverStockFaible();

    List<Stock> trouverEnRupture();

    List<Mouvement> trouverHistoriqueMouvements(Integer idStock);
}
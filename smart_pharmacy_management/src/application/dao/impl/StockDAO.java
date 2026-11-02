package application.dao.impl;

import application.model.Medicament;
import application.model.Mouvement;
import application.model.Stock;

import java.sql.Date;
import java.util.List;
import java.util.Map;

public interface StockDAO {

    void creerStockInitial(Medicament medicament, int quantiteInitiale);

    void enregistrerEntree(Integer idMedicament, int quantite);

    void enregistrerSortie(Integer idMedicament, int quantite);

    // Sortie totale pour destruction de produits périmés : ramène la quantité à 0
    // et trace un mouvement de type PEREMPTION (section 4.5, 5.1).
    void enregistrerSortiePourPeremption(Integer idMedicament);

    Stock trouverParMedicament(Integer idMedicament);

    List<Stock> trouverTous();

    List<Stock> trouverStockFaible();

    List<Stock> trouverEnRupture();

    List<Mouvement> trouverHistoriqueMouvements(Integer idStock);

    // Dernière date de mouvement par stock, en une seule requête (évite le N+1
    // lors de l'affichage de la colonne "Date" du tableau de stock).
    Map<Integer, Date> trouverDernieresDatesMouvements();
}
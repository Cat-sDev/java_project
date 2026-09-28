package application.dao;

import application.dao.impl.StockDAO;
import application.exception.DAOException;
import application.model.Medicament;
import application.model.Mouvement;
import application.model.Stock;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockDAOImp implements StockDAO {

    @Override
    public void creerStockInitial(Medicament medicament, int quantiteInitiale) {
        String sql = "INSERT INTO STOCK (IDMED, QUANTIEDISPONIBLE) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, medicament.getIdMedicament());
            ps.setInt(2, quantiteInitiale);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la création du stock initial", e);
        }
    }

    @Override
    public void enregistrerEntree(Integer idMedicament, int quantite) {
        executerDansUneTransaction(conn ->
                enregistrerMouvementAvecConnexion(conn, idMedicament, quantite, "ENTREE"));
    }

    @Override
    public void enregistrerSortie(Integer idMedicament, int quantite) {
        executerDansUneTransaction(conn ->
                enregistrerMouvementAvecConnexion(conn, idMedicament, -quantite, "SORTIE"));
    }

    @Override
    public void enregistrerSortiePourPeremption(Integer idMedicament) {
        executerDansUneTransaction(conn -> {
            int quantite = lireQuantiteDisponible(conn, idMedicament);
            enregistrerMouvementAvecConnexion(conn, idMedicament, -quantite, "PEREMPTION");
        });
    }

    private int lireQuantiteDisponible(Connection conn, Integer idMedicament) throws SQLException {
        String selectStock = "SELECT QUANTIEDISPONIBLE FROM STOCK WHERE IDMED = ?";
        try (PreparedStatement ps = conn.prepareStatement(selectStock)) {
            ps.setInt(1, idMedicament);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DAOException("Aucun stock trouvé pour le médicament id " + idMedicament);
                }
                return rs.getInt("QUANTIEDISPONIBLE");
            }
        }
    }

    void enregistrerMouvementAvecConnexion(Connection conn, Integer idMedicament, int variation, String type) throws SQLException {
        String selectStock = "SELECT IDSTOC, QUANTIEDISPONIBLE FROM STOCK WHERE IDMED = ? FOR UPDATE";
        String updateStock = "UPDATE STOCK SET QUANTIEDISPONIBLE = ? WHERE IDSTOC = ?";
        String insertMouvement = "INSERT INTO MOUVEMENT (IDSTOC, TYPE, QUANTITE, DATEMOUV) VALUES (?, ?, ?, ?)";

        int idStock;
        int quantiteActuelle;

        try (PreparedStatement ps = conn.prepareStatement(selectStock)) {
            ps.setInt(1, idMedicament);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new DAOException("Aucun stock trouvé pour le médicament id " + idMedicament);
                }
                idStock = rs.getInt("IDSTOC");
                quantiteActuelle = rs.getInt("QUANTIEDISPONIBLE");
            }
        }

        int nouvelleQuantite = quantiteActuelle + variation;
        if (nouvelleQuantite < 0) {
            throw new DAOException(
                    "Stock insuffisant : quantité disponible (" + quantiteActuelle +
                            ") inférieure à la quantité demandée (" + (-variation) + ").");
        }

        try (PreparedStatement ps = conn.prepareStatement(updateStock)) {
            ps.setInt(1, nouvelleQuantite);
            ps.setInt(2, idStock);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = conn.prepareStatement(insertMouvement)) {
            ps.setInt(1, idStock);
            ps.setString(2, type);
            ps.setInt(3, Math.abs(variation));
            ps.setDate(4, new java.sql.Date(System.currentTimeMillis()));
            ps.executeUpdate();
        }
    }

    void enregistrerSortieAvecConnexion(Connection conn, Integer idMedicament, int quantite) throws SQLException {
        enregistrerMouvementAvecConnexion(conn, idMedicament, -quantite, "SORTIE");
    }

    // Petit utilitaire pour éviter de répéter try/setAutoCommit/commit/rollback partout.
    private void executerDansUneTransaction(ConsommateurSQL action) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                action.executer(conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof DAOException) throw (DAOException) e;
                throw new DAOException("Erreur lors du mouvement de stock", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors du mouvement de stock", e);
        }
    }

    @FunctionalInterface
    private interface ConsommateurSQL {
        void executer(Connection conn) throws SQLException;
    }

    @Override
    public Stock trouverParMedicament(Integer idMedicament) {
        String sql = "SELECT s.IDSTOC, s.QUANTIEDISPONIBLE, m.IDMED " +
                "FROM STOCK s JOIN MEDICAMENT m ON s.IDMED = m.IDMED WHERE m.IDMED = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMedicament);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Medicament medicament = new MedicamentDAOImp().trouverParId(rs.getInt("IDMED"));
                return new Stock(rs.getInt("IDSTOC"), medicament, rs.getInt("QUANTIEDISPONIBLE"));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du stock par médicament", e);
        }
    }

    @Override
    public List<Stock> trouverTous() {
        String sql = "SELECT IDSTOC, IDMED, QUANTIEDISPONIBLE FROM STOCK";
        return executerRequeteStock(sql, null);
    }

    @Override
    public List<Stock> trouverStockFaible() {
        String sql = "SELECT s.IDSTOC, s.IDMED, s.QUANTIEDISPONIBLE FROM STOCK s " +
                "JOIN MEDICAMENT m ON s.IDMED = m.IDMED " +
                "WHERE s.QUANTIEDISPONIBLE > 0 AND s.QUANTIEDISPONIBLE <= m.SEUILMINIMAL";
        return executerRequeteStock(sql, null);
    }

    @Override
    public List<Stock> trouverEnRupture() {
        String sql = "SELECT IDSTOC, IDMED, QUANTIEDISPONIBLE FROM STOCK WHERE QUANTIEDISPONIBLE = 0";
        return executerRequeteStock(sql, null);
    }

    private List<Stock> executerRequeteStock(String sql, Integer parametre) {
        List<Stock> stocks = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (parametre != null) ps.setInt(1, parametre);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Medicament medicament = new MedicamentDAOImp().trouverParId(rs.getInt("IDMED"));
                    stocks.add(new Stock(rs.getInt("IDSTOC"), medicament,
                            obtenirQuantite(rs)));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des stocks", e);
        }
        return stocks;
    }

    private int obtenirQuantite(ResultSet rs) throws SQLException {
        try {
            return rs.getInt("QUANTIEDISPONIBLE");
        } catch (SQLException e) {
            return 0;
        }
    }

    @Override
    public List<Mouvement> trouverHistoriqueMouvements(Integer idStock) {
        String sql = "SELECT IDMOUV, TYPE, QUANTITE, DATEMOUV FROM MOUVEMENT " +
                "WHERE IDSTOC = ? ORDER BY DATEMOUV DESC";

        List<Mouvement> mouvements = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idStock);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mouvement mvt = new Mouvement();
                    mvt.setIdMouvement(rs.getInt("IDMOUV"));
                    mvt.setTypeMouvement(rs.getString("TYPE"));
                    mvt.setQuantiteMouvement(rs.getInt("QUANTITE"));
                    mvt.setDateMouvement(rs.getDate("DATEMOUV"));
                    mouvements.add(mvt);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération de l'historique des mouvements", e);
        }
        return mouvements;
    }
}
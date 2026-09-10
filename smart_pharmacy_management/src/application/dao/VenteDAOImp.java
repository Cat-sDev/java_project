package application.dao;

import application.dao.impl.VenteDAO;
import application.exception.DAOException;
import application.model.DetailVente;
import application.model.Vente;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VenteDAOImp implements VenteDAO {

    private final StockDAOImp stockDAOImp = new StockDAOImp();

    @Override
    public void enregistrerVente(Vente vente, List<DetailVente> lignes) {
        if (lignes == null || lignes.isEmpty()) {
            throw new DAOException("Une vente doit contenir au moins un médicament.");
        }

        String sqlVente = "INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL) VALUES (?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT) VALUES (?, ?, ?, ?, ?)";

        // Recalcul systématique du montant : on ne fait jamais confiance
        // à une valeur transmise depuis l'écran de vente.
        double montantTotal = 0;
        for (DetailVente ligne : lignes) {
            double montant = ligne.getQuantite() * ligne.getPrixUnitaire();
            ligne.setMontant(montant);
            montantTotal += montant;
        }
        vente.setMontantTotal(montantTotal);

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlVente, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, vente.getIdClient());
                    ps.setInt(2, vente.getIdUtilisateur());
                    ps.setTimestamp(3, vente.getDateVente());
                    ps.setDouble(4, vente.getMontantTotal());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) vente.setIdVente(keys.getInt(1));
                    }
                }

                for (DetailVente ligne : lignes) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlDetail, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, ligne.getIdMedicament());
                        ps.setInt(2, vente.getIdVente());
                        ps.setInt(3, ligne.getQuantite());
                        ps.setDouble(4, ligne.getPrixUnitaire());
                        ps.setDouble(5, ligne.getMontant());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) ligne.setIdDetail(keys.getInt(1));
                        }
                    }
                    // Même connexion/transaction : si le stock est insuffisant,
                    // TOUT est annulé (VENTE + DETAILVENTE déjà insérées comprises).
                    stockDAOImp.enregistrerSortieAvecConnexion(conn, ligne.getIdMedicament(), ligne.getQuantite());
                }

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                if (e instanceof DAOException) throw (DAOException) e;
                throw new DAOException("Erreur lors de l'enregistrement de la vente", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de l'enregistrement de la vente", e);
        }
    }

    @Override
    public Vente trouverParId(Integer idVente) {
        String sql = "SELECT IDVENT, IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL FROM VENTE WHERE IDVENT = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToVente(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de la vente par id", e);
        }
    }

    @Override
    public List<Vente> trouverTous() {
        return executerRequeteVentes(
                "SELECT IDVENT, IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL FROM VENTE ORDER BY DATEVENTE DESC", null);
    }

    @Override
    public List<Vente> trouverParClient(Integer idClient) {
        return executerRequeteVentes(
                "SELECT IDVENT, IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL FROM VENTE WHERE IDCL = ? ORDER BY DATEVENTE DESC",
                idClient);
    }

    @Override
    public List<Vente> trouverParPeriode(java.sql.Date debut, java.sql.Date fin) {
        String sql = "SELECT IDVENT, IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL FROM VENTE " +
                "WHERE DATEVENTE BETWEEN ? AND ? ORDER BY DATEVENTE DESC";
        List<Vente> ventes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, new Timestamp(debut.getTime()));
            ps.setTimestamp(2, new Timestamp(fin.getTime()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ventes.add(mapResultSetToVente(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche des ventes par période", e);
        }
        return ventes;
    }

    private List<Vente> executerRequeteVentes(String sql, Integer parametreId) {
        List<Vente> ventes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parametreId != null) ps.setInt(1, parametreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ventes.add(mapResultSetToVente(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des ventes", e);
        }
        return ventes;
    }

    private Vente mapResultSetToVente(ResultSet rs) throws SQLException {
        Vente vente = new Vente();
        vente.setIdVente(rs.getInt("IDVENT"));
        vente.setIdClient(rs.getInt("IDCL"));
        vente.setIdUtilisateur(rs.getInt("IDUTIL"));
        vente.setDateVente(rs.getTimestamp("DATEVENTE"));
        vente.setMontantTotal(rs.getDouble("MONTANTTOTAL"));
        return vente;
    }
}
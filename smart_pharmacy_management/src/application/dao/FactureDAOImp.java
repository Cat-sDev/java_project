package application.dao;

import application.dao.impl.FactureDAO;
import application.exception.DAOException;
import application.model.Facture;
import application.util.DatabaseConnection;

import java.sql.*;
import java.time.Year;

public class FactureDAOImp implements FactureDAO {

    @Override
    public Facture trouverParVente(Integer idVente) {
        String sql = "SELECT IDFAC, IDVENT, NUMERO, DATEFACTURE, MONNTANTTOTAL FROM FACTURE WHERE IDVENT = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToFacture(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de la facture", e);
        }
    }

    // Une vente = au plus une facture (contrainte UNQ_FACTURE_VENTE sur IDVENT).
    // Le numéro est dérivé de l'IDFAC généré : garanti unique, sans requête de vérification.
    @Override
    public Facture trouverOuCreerPourVente(Integer idVente, double montantTotal) {
        Facture existante = trouverParVente(idVente);
        if (existante != null) return existante;

        String sqlInsert = "INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL) VALUES (?, ?, ?)";
        String sqlNumero = "UPDATE FACTURE SET NUMERO = ? WHERE IDFAC = ?";
        Timestamp maintenant = new Timestamp(System.currentTimeMillis());

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idFacture;
                try (PreparedStatement ps = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idVente);
                    ps.setTimestamp(2, maintenant);
                    ps.setDouble(3, montantTotal);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new DAOException("Échec de la création de la facture.");
                        idFacture = keys.getInt(1);
                    }
                }

                String numero = String.format("FAC-%d-%06d", Year.now().getValue(), idFacture);
                try (PreparedStatement ps = conn.prepareStatement(sqlNumero)) {
                    ps.setString(1, numero);
                    ps.setInt(2, idFacture);
                    ps.executeUpdate();
                }

                conn.commit();

                Facture facture = new Facture(idVente, numero, maintenant, montantTotal);
                facture.setIdFacture(idFacture);
                return facture;

            } catch (SQLIntegrityConstraintViolationException e) {
                conn.rollback();
                // Une facture a été créée entre-temps pour cette vente : on relit celle qui existe.
                Facture concurrente = trouverParVente(idVente);
                if (concurrente != null) return concurrente;
                throw new DAOException("Impossible de créer la facture pour la vente " + idVente, e);
            } catch (SQLException e) {
                conn.rollback();
                throw new DAOException("Erreur lors de la création de la facture", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de la création de la facture", e);
        }
    }

    private Facture mapResultSetToFacture(ResultSet rs) throws SQLException {
        Facture facture = new Facture();
        facture.setIdFacture(rs.getInt("IDFAC"));
        facture.setIdVente(rs.getInt("IDVENT"));
        facture.setNumero(rs.getString("NUMERO"));
        facture.setDateFacture(rs.getTimestamp("DATEFACTURE"));
        facture.setMontantTotal(rs.getDouble("MONNTANTTOTAL"));
        return facture;
    }
}
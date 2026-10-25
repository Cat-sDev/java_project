package application.dao;

import application.dao.impl.OrdonnanceDAO;
import application.exception.DAOException;
import application.model.Ordonnance;
import application.util.DatabaseConnection;

import java.io.ByteArrayInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

public class OrdonnanceDAOImp implements OrdonnanceDAO {

    void ajouterAvecConnexion(Connection conn, Ordonnance ordonnance) throws SQLException {
        String sql = "INSERT INTO ORDONNANCE "
                + "(IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Timestamp maintenant = new Timestamp(System.currentTimeMillis());
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, ordonnance.getIdClient());
            ps.setString(2, ordonnance.getNomOriginal());
            ps.setString(3, ordonnance.getTypeMime());
            ps.setLong(4, ordonnance.getTaille());
            ps.setBinaryStream(5, new ByteArrayInputStream(ordonnance.getContenu()),
                    ordonnance.getContenu().length);
            ps.setTimestamp(6, maintenant);
            ps.setString(7, ordonnance.getStatut());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ordonnance.setIdOrdonnance(keys.getInt(1));
                }
            }
        }
        ordonnance.setDateUpload(maintenant);
    }

    @Override
    public Ordonnance trouverParId(Integer idOrdonnance) {
        String sql = "SELECT IDORD, IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, "
                + "DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE "
                + "FROM ORDONNANCE WHERE IDORD = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrdonnance);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Ordonnance ordonnance = new Ordonnance();
                ordonnance.setIdOrdonnance(rs.getInt("IDORD"));
                ordonnance.setIdClient(rs.getInt("IDCL"));
                ordonnance.setNomOriginal(rs.getString("NOMORIGINAL"));
                ordonnance.setTypeMime(rs.getString("TYPEMIME"));
                ordonnance.setTaille(rs.getLong("TAILLE"));
                ordonnance.setContenu(rs.getBytes("CONTENU"));
                ordonnance.setDateUpload(rs.getTimestamp("DATEUPLOAD"));
                ordonnance.setStatut(rs.getString("STATUT"));
                int idPharmacien = rs.getInt("IDPHARMACIEN");
                if (!rs.wasNull()) {
                    ordonnance.setIdPharmacien(idPharmacien);
                }
                ordonnance.setDateControle(rs.getTimestamp("DATECONTROLE"));
                return ordonnance;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de l'ordonnance", e);
        }
    }

    @Override
    public void modifierStatut(Integer idOrdonnance, String statut, Integer idPharmacien) {
        String sql = "UPDATE ORDONNANCE SET STATUT = ?, IDPHARMACIEN = ?, "
                + "DATECONTROLE = CURRENT_TIMESTAMP WHERE IDORD = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut);
            if (idPharmacien == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, idPharmacien);
            }
            ps.setInt(3, idOrdonnance);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Ordonnance introuvable.");
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la mise à jour de l'ordonnance", e);
        }
    }
}

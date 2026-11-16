package application.dao;

import application.dao.impl.JournalActiviteDAO;
import application.exception.DAOException;
import application.model.JournalEntree;
import application.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Journal d'activité (table JOURNALACTIVITE, CDC 3.1).
 *
 * L'écriture est volontairement la plus simple possible : un INSERT ponctuel,
 * sans transaction — le journal est un effet de bord, jamais une gêne pour
 * l'opération métier qu'il trace.
 */
public class JournalActiviteDAOImp implements JournalActiviteDAO {

    @Override
    public void enregistrer(Integer idUtilisateur, String action) {
        String sql = "INSERT INTO JOURNALACTIVITE (IDUTIL, ACTION, DATEHEURE) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.setString(2, action);
            ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'écriture dans le journal d'activité", e);
        }
    }

    @Override
    public List<JournalEntree> lister(int limite) {
        String sql = "SELECT j.IDJOURNAL, j.ACTION, j.DATEHEURE, u.PRENOM, u.NOM " +
                "FROM JOURNALACTIVITE j JOIN UTILISATEUR u ON u.IDUTIL = j.IDUTIL " +
                "ORDER BY j.DATEHEURE DESC, j.IDJOURNAL DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                return lireEntrees(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la lecture du journal d'activité", e);
        }
    }

    @Override
    public List<JournalEntree> listerParUtilisateur(Integer idUtilisateur, int limite) {
        String sql = "SELECT j.IDJOURNAL, j.ACTION, j.DATEHEURE, u.PRENOM, u.NOM " +
                "FROM JOURNALACTIVITE j JOIN UTILISATEUR u ON u.IDUTIL = j.IDUTIL " +
                "WHERE j.IDUTIL = ? ORDER BY j.DATEHEURE DESC, j.IDJOURNAL DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                return lireEntrees(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la lecture du journal d'activité du client", e);
        }
    }

    private List<JournalEntree> lireEntrees(ResultSet rs) throws SQLException {
        List<JournalEntree> entrées = new ArrayList<>();
        while (rs.next()) {
            Timestamp dateHeure = rs.getTimestamp("DATEHEURE");
            String utilisateur = rs.getString("PRENOM") + " " + rs.getString("NOM");
            entrées.add(new JournalEntree(
                    rs.getInt("IDJOURNAL"), utilisateur,
                    rs.getString("ACTION"),
                    dateHeure != null ? dateHeure.toLocalDateTime() : null));
        }
        return entrées;
    }
}
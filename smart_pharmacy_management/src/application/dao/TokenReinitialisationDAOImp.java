package application.dao;

import application.dao.impl.TokenReinitialisationDAO;
import application.exception.DAOException;
import application.model.TokenReinitialisation;
import application.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class TokenReinitialisationDAOImp implements TokenReinitialisationDAO {

    private static final int DUREE_VALIDITE_MINUTES = 30;

    @Override
    public void creer(Integer idUtil, String tokenHache, LocalDateTime dateExpiration) {
        String sql = "INSERT INTO TOKEN_REINITIALISATION (IDUTIL, TOKEN_HACHE, DATE_EXPIRATION) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idUtil);
            ps.setString(2, tokenHache);
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(dateExpiration));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la création du token de réinitialisation", e);
        }
    }

    @Override
    public TokenReinitialisation trouverParTokenHache(String tokenHache) {
        String sql = "SELECT IDTOKEN, IDUTIL, TOKEN_HACHE, DATE_EXPIRATION, UTILISE " +
                "FROM TOKEN_REINITIALISATION WHERE TOKEN_HACHE = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHache);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                TokenReinitialisation token = new TokenReinitialisation();
                token.setIdToken(rs.getInt("IDTOKEN"));
                token.setIdUtil(rs.getInt("IDUTIL"));
                token.setTokenHache(rs.getString("TOKEN_HACHE"));
                java.sql.Timestamp ts = rs.getTimestamp("DATE_EXPIRATION");
                token.setDateExpiration(ts != null ? ts.toLocalDateTime() : null);
                token.setUtilise(rs.getBoolean("UTILISE"));
                return token;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du token de réinitialisation", e);
        }
    }

    @Override
    public void marquerUtilise(Integer idToken) {
        String sql = "UPDATE TOKEN_REINITIALISATION SET UTILISE = 1 WHERE IDTOKEN = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idToken);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du marquage du token comme utilisé", e);
        }
    }

    @Override
    public void supprimerExpires() {
        String sql = "DELETE FROM TOKEN_REINITIALISATION WHERE DATE_EXPIRATION < ? OR UTILISE = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du nettoyage des tokens expirés", e);
        }
    }

    @Override
    public int getDureeValiditeMinutes() {
        return DUREE_VALIDITE_MINUTES;
    }
}

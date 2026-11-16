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
import java.util.ArrayList;
import java.util.List;

public class OrdonnanceDAOImp implements OrdonnanceDAO {

    private static final String COLONNES = "IDORD, IDCL, NOMORIGINAL, TYPEMIME, TAILLE, "
            + "CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE";
    private static final String COLONNES_ALIAS = "o.IDORD, o.IDCL, o.NOMORIGINAL, o.TYPEMIME, "
            + "o.TAILLE, o.CONTENU, o.DATEUPLOAD, o.STATUT, o.IDPHARMACIEN, o.DATECONTROLE";

    private final ClientDAOImpl clientDAO = new ClientDAOImpl();

    @Override
    public void ajouter(Ordonnance ordonnance) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            ajouterAvecConnexion(conn, ordonnance);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'enregistrement de l'ordonnance", e);
        }
    }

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
        String sql = "SELECT " + COLONNES + " FROM ORDONNANCE WHERE IDORD = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrdonnance);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de l'ordonnance", e);
        }
    }

    @Override
    public List<Ordonnance> trouverParClient(Integer idClient) {
        String sql = "SELECT " + COLONNES + " FROM ORDONNANCE "
                + "WHERE IDCL = ? ORDER BY DATEUPLOAD DESC, IDORD DESC";
        return executerListe(sql, idClient);
    }

    @Override
    public List<Ordonnance> trouverEnAttenteSansReservation() {
        String sql = "SELECT " + COLONNES_ALIAS + " FROM ORDONNANCE o "
                + "WHERE o.STATUT = ? AND NOT EXISTS ("
                + "SELECT 1 FROM RESERVATION r WHERE r.IDORD = o.IDORD) "
                + "ORDER BY o.DATEUPLOAD, o.IDORD";
        return executerListe(sql, Ordonnance.STATUT_EN_ATTENTE);
    }

    @Override
    public int compterEnAttenteSansReservation() {
        String sql = "SELECT COUNT(*) FROM ORDONNANCE o "
                + "WHERE o.STATUT = ? AND NOT EXISTS ("
                + "SELECT 1 FROM RESERVATION r WHERE r.IDORD = o.IDORD)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Ordonnance.STATUT_EN_ATTENTE);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des ordonnances en attente", e);
        }
    }

    @Override
    public boolean aDesReservations(Integer idOrdonnance) {
        String sql = "SELECT 1 FROM RESERVATION WHERE IDORD = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrdonnance);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la vérification des réservations de l'ordonnance", e);
        }
    }

    private List<Ordonnance> executerListe(String sql, Object parametre) {
        List<Ordonnance> ordonnances = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parametre instanceof Integer entier) {
                ps.setInt(1, entier);
            } else {
                ps.setString(1, (String) parametre);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ordonnances.add(mapper(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des ordonnances", e);
        }
        return ordonnances;
    }

    private Ordonnance mapper(ResultSet rs) throws SQLException {
        Ordonnance ordonnance = new Ordonnance();
        ordonnance.setIdOrdonnance(rs.getInt("IDORD"));
        int idClient = rs.getInt("IDCL");
        ordonnance.setIdClient(idClient);
        if (!rs.wasNull()) {
            ordonnance.setClient(clientDAO.trouverParId(idClient));
        }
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

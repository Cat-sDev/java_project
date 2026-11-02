package application.dao;

import application.dao.impl.PaiementDAO;
import application.exception.DAOException;
import application.model.Paiement;
import application.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Locale;

public class PaiementDAOImp implements PaiementDAO {

    private static final String COLONNES =
            "IDPAIEMENT, IDLOT, IDCL, NUMEROFACTURE, MONTANT, MOYEN, STATUT, "
                    + "REFERENCE, DATECREATION, DATEEXPIRATION, DATECONFIRMATION, "
                    + "IDPHARMACIEN, IDVENT";

    @Override
    public Paiement trouverParLot(Integer idLot) {
        String sql = "SELECT " + COLONNES + " FROM PAIEMENT WHERE IDLOT = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idLot);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du paiement", e);
        }
    }

    @Override
    public Paiement trouverParReference(String reference) {
        String sql = "SELECT " + COLONNES + " FROM PAIEMENT WHERE REFERENCE = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSet(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du paiement", e);
        }
    }

    @Override
    public void creer(Paiement paiement) {
        String sql = "INSERT INTO PAIEMENT "
                + "(IDLOT, IDCL, NUMEROFACTURE, MONTANT, MOYEN, STATUT, REFERENCE, "
                + "DATECREATION, DATEEXPIRATION, DATECONFIRMATION, IDPHARMACIEN, IDVENT) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        if (paiement.getDateCreation() == null) {
            paiement.setDateCreation(new Timestamp(System.currentTimeMillis()));
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, paiement.getIdLot());
            ps.setInt(2, paiement.getIdClient());
            ps.setString(3, paiement.getNumeroFacture());
            ps.setDouble(4, paiement.getMontant());
            ps.setString(5, paiement.getMoyen());
            ps.setString(6, paiement.getStatut());
            ps.setString(7, paiement.getReference());
            ps.setTimestamp(8, paiement.getDateCreation());
            ps.setTimestamp(9, paiement.getDateExpiration());
            ps.setTimestamp(10, paiement.getDateConfirmation());
            if (paiement.getIdPharmacien() == null) {
                ps.setNull(11, Types.INTEGER);
            } else {
                ps.setInt(11, paiement.getIdPharmacien());
            }
            if (paiement.getIdVente() == null) {
                ps.setNull(12, Types.INTEGER);
            } else {
                ps.setInt(12, paiement.getIdVente());
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    paiement.setIdPaiement(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Impossible de créer le paiement : cette commande "
                    + "possède peut-être déjà un paiement.", e);
        }
    }

    @Override
    public boolean mettreAJourEnAttente(Paiement paiement) {
        String sql = "UPDATE PAIEMENT SET NUMEROFACTURE = ?, MONTANT = ?, MOYEN = ?, "
                + "STATUT = ?, REFERENCE = ?, DATECREATION = ?, DATEEXPIRATION = ?, "
                + "DATECONFIRMATION = NULL, IDPHARMACIEN = NULL "
                + "WHERE IDPAIEMENT = ? AND STATUT <> ? AND IDVENT IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paiement.getNumeroFacture());
            ps.setDouble(2, paiement.getMontant());
            ps.setString(3, paiement.getMoyen());
            ps.setString(4, paiement.getStatut());
            ps.setString(5, paiement.getReference());
            ps.setTimestamp(6, paiement.getDateCreation());
            ps.setTimestamp(7, paiement.getDateExpiration());
            ps.setInt(8, paiement.getIdPaiement());
            ps.setString(9, Paiement.STATUT_CONFIRME);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la mise à jour du paiement", e);
        }
    }

    @Override
    public boolean confirmerSimulation(Integer idPaiement, Timestamp dateConfirmation) {
        String sql = "UPDATE PAIEMENT SET STATUT = ?, DATECONFIRMATION = ?, "
                + "DATEEXPIRATION = NULL WHERE IDPAIEMENT = ? AND STATUT = ? "
                + "AND (DATEEXPIRATION IS NULL OR DATEEXPIRATION > ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Paiement.STATUT_CONFIRME);
            ps.setTimestamp(2, dateConfirmation);
            ps.setInt(3, idPaiement);
            ps.setString(4, Paiement.STATUT_EN_ATTENTE);
            ps.setTimestamp(5, dateConfirmation);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la confirmation du paiement", e);
        }
    }

    @Override
    public boolean confirmerEspeces(Integer idPaiement, Integer idPharmacien,
                                    Timestamp dateConfirmation) {
        String sql = "UPDATE PAIEMENT SET STATUT = ?, MOYEN = ?, DATECONFIRMATION = ?, "
                + "DATEEXPIRATION = NULL, IDPHARMACIEN = ? "
                + "WHERE IDPAIEMENT = ? AND STATUT <> ? AND IDVENT IS NULL";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Paiement.STATUT_CONFIRME);
            ps.setString(2, Paiement.MOYEN_CASH);
            ps.setTimestamp(3, dateConfirmation);
            if (idPharmacien == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, idPharmacien);
            }
            ps.setInt(5, idPaiement);
            ps.setString(6, Paiement.STATUT_CONFIRME);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la confirmation du paiement en espèces", e);
        }
    }

    @Override
    public int expirerEnAttente(Timestamp maintenant) {
        String sql = "UPDATE PAIEMENT SET STATUT = ? WHERE STATUT = ? "
                + "AND DATEEXPIRATION IS NOT NULL AND DATEEXPIRATION <= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Paiement.STATUT_EXPIRE);
            ps.setString(2, Paiement.STATUT_EN_ATTENTE);
            ps.setTimestamp(3, maintenant);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'expiration des paiements", e);
        }
    }

    @Override
    public void lierVenteAvecConnexion(Connection conn, Integer idLot, Integer idVente)
            throws SQLException {
        String sql = "UPDATE PAIEMENT SET IDVENT = ? WHERE IDLOT = ? AND STATUT = ? "
                + "AND IDVENT IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            ps.setInt(2, idLot);
            ps.setString(3, Paiement.STATUT_CONFIRME);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Le paiement de la commande R-"
                        + String.format(Locale.ROOT, "%05d", idLot) + " n'est pas confirmé.");
            }
        }
    }

    private Paiement mapResultSet(ResultSet rs) throws SQLException {
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(rs.getInt("IDPAIEMENT"));
        paiement.setIdLot(rs.getInt("IDLOT"));
        paiement.setIdClient(rs.getInt("IDCL"));
        paiement.setNumeroFacture(rs.getString("NUMEROFACTURE"));
        paiement.setMontant(rs.getDouble("MONTANT"));
        paiement.setMoyen(rs.getString("MOYEN"));
        paiement.setStatut(rs.getString("STATUT"));
        paiement.setReference(rs.getString("REFERENCE"));
        paiement.setDateCreation(rs.getTimestamp("DATECREATION"));
        paiement.setDateExpiration(rs.getTimestamp("DATEEXPIRATION"));
        paiement.setDateConfirmation(rs.getTimestamp("DATECONFIRMATION"));
        paiement.setIdPharmacien(entierNullable(rs, "IDPHARMACIEN"));
        paiement.setIdVente(entierNullable(rs, "IDVENT"));
        return paiement;
    }

    private Integer entierNullable(ResultSet rs, String colonne) throws SQLException {
        int valeur = rs.getInt(colonne);
        return rs.wasNull() ? null : valeur;
    }
}

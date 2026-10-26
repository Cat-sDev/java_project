package application.dao;

import application.dao.impl.ReservationDAO;
import application.exception.DAOException;
import application.model.Client;
import application.model.Medicament;
import application.model.Ordonnance;
import application.model.Reservation;
import application.model.ResumeDemandesClient;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReservationDAOImp implements ReservationDAO {

    private static final String COLONNES = "IDRES, IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD";

    private final ClientDAOImpl clientDAO = new ClientDAOImpl();
    private final MedicamentDAOImp medicamentDAO = new MedicamentDAOImp();
    private final OrdonnanceDAOImp ordonnanceDAO = new OrdonnanceDAOImp();

    // Un panier client = plusieurs lignes insérées dans UNE transaction (tout ou rien).
    @Override
    public void ajouter(List<Reservation> reservations) {
        ajouter(reservations, null);
    }

    @Override
    public void ajouter(List<Reservation> reservations, Ordonnance ordonnance) {
        if (reservations == null || reservations.isEmpty()) {
            throw new DAOException("Aucune ligne de réservation à enregistrer.");
        }
        String sql = "INSERT INTO RESERVATION "
                + "(IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Timestamp maintenant = new Timestamp(System.currentTimeMillis());
        Integer idClient = reservations.get(0).getClient() == null
                ? null : reservations.get(0).getClient().getIdClient();
        if (idClient == null) {
            throw new DAOException("Client manquant pour la réservation.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idLot = insererLot(conn, idClient, maintenant);

                if (ordonnance != null) {
                    ordonnanceDAO.ajouterAvecConnexion(conn, ordonnance);
                }

                for (Reservation reservation : reservations) {
                    if (reservation.getDateReservation() == null) {
                        reservation.setDateReservation(maintenant);
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, idLot);
                        ps.setInt(2, reservation.getMedicament().getIdMedicament());
                        ps.setInt(3, reservation.getClient().getIdClient());
                        ps.setTimestamp(4, reservation.getDateReservation());
                        ps.setInt(5, reservation.getQuantite());
                        ps.setString(6, reservation.getStatut());
                        if (ordonnance == null) {
                            ps.setNull(7, Types.INTEGER);
                        } else {
                            ps.setInt(7, ordonnance.getIdOrdonnance());
                        }
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) reservation.setIdReservation(keys.getInt(1));
                        }
                        reservation.setIdLot(idLot);
                        reservation.setIdOrdonnance(ordonnance == null ? null : ordonnance.getIdOrdonnance());
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DAOException("Erreur lors de l'enregistrement des demandes", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de l'enregistrement des demandes", e);
        }
    }

    private int insererLot(Connection conn, Integer idClient, Timestamp date) throws SQLException {
        String sql = "INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idClient);
            ps.setTimestamp(2, date);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Impossible de créer le numéro de réservation.");
    }

    @Override
    public void modifierStatut(List<Integer> idReservations, String nouveauStatut) {
        if (idReservations == null || idReservations.isEmpty()) return;

        // Seuls des "?" sont concaténés, jamais une valeur saisie.
        String marqueurs = String.join(",", Collections.nCopies(idReservations.size(), "?"));
        String sql = "UPDATE RESERVATION SET STATUT = ? WHERE IDRES IN (" + marqueurs + ")";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nouveauStatut);
            for (int i = 0; i < idReservations.size(); i++) {
                ps.setInt(i + 2, idReservations.get(i));
            }
            if (ps.executeUpdate() != idReservations.size()) {
                throw new DAOException("Une ou plusieurs demandes sont introuvables.");
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la mise à jour du statut", e);
        }
    }

    // Appelée par VenteDAOImp dans SA transaction (même schéma que
    // StockDAOImp.enregistrerSortieAvecConnexion) : la vente et la clôture des demandes
    // réussissent ou échouent ensemble. Le "AND STATUT = ?" empêche de vendre deux fois
    // la même demande si elle a été traitée entre-temps depuis un autre poste.
    void cloturerAvecConnexion(Connection conn, Reservation reservation, String statutAttendu) throws SQLException {
        String sql = "UPDATE RESERVATION SET QUANTITE = ?, STATUT = ? WHERE IDRES = ? AND STATUT = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservation.getQuantite());
            ps.setString(2, reservation.getStatut());
            ps.setInt(3, reservation.getIdReservation());
            ps.setString(4, statutAttendu);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("La demande n°" + reservation.getIdReservation()
                        + " n'est plus « " + statutAttendu + " » : elle a déjà été traitée.");
            }
        }
    }

    @Override
    public int annulerExpirees(Timestamp limite) {
        String sql = "UPDATE RESERVATION SET STATUT = ? "
                + "WHERE STATUT IN (?, ?) AND DATERES IS NOT NULL AND DATERES <= ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Reservation.STATUT_ANNULEE);
            ps.setString(2, Reservation.STATUT_EN_ATTENTE);
            ps.setString(3, Reservation.STATUT_CONFIRMEE);
            ps.setTimestamp(4, limite);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'annulation des réservations expirées", e);
        }
    }

    @Override
    public Reservation trouverParId(Integer idReservation) {
        String sql = "SELECT " + COLONNES + " FROM RESERVATION WHERE IDRES = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idReservation);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToReservation(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de la demande", e);
        }
    }

    @Override
    public List<Reservation> trouverParClient(Integer idClient) {
        return executerRequete(
                "SELECT " + COLONNES + " FROM RESERVATION WHERE IDCL = ? "
                        + "ORDER BY DATERES DESC, IDLOT DESC, IDRES",
                idClient, null);
    }

    @Override
    public List<Reservation> trouverParClientEtStatut(Integer idClient, String statut) {
        return executerRequete(
                "SELECT " + COLONNES + " FROM RESERVATION WHERE IDCL = ? AND STATUT = ? "
                        + "ORDER BY DATERES, IDLOT, IDRES",
                idClient, statut);
    }

    private List<Reservation> executerRequete(String sql, Integer idClient, String statut) {
        List<Reservation> reservations = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            if (statut != null) ps.setString(2, statut);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) reservations.add(mapResultSetToReservation(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des demandes", e);
        }
        return reservations;
    }

    // Une seule requête GROUP BY : aucun changement de schéma. Les statuts sont passés en
// paramètres (jamais écrits en dur), comme partout ailleurs dans le DAO.
    @Override
    public List<ResumeDemandesClient> resumerDemandesParClient() {
        String sql = "SELECT IDCL, " +
                "SUM(CASE WHEN STATUT = ? THEN 1 ELSE 0 END) AS NB_ATTENTE, " +
                "SUM(CASE WHEN STATUT = ? THEN 1 ELSE 0 END) AS NB_CONFIRMEES, " +
                "MIN(DATERES) AS PLUS_ANCIENNE " +
                "FROM RESERVATION WHERE STATUT IN (?, ?) " +
                "GROUP BY IDCL ORDER BY PLUS_ANCIENNE";

        List<ResumeDemandesClient> resumes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Reservation.STATUT_EN_ATTENTE);
            ps.setString(2, Reservation.STATUT_CONFIRMEE);
            ps.setString(3, Reservation.STATUT_EN_ATTENTE);
            ps.setString(4, Reservation.STATUT_CONFIRMEE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Client client = clientDAO.trouverParId(rs.getInt("IDCL"));
                    if (client == null) continue;
                    resumes.add(new ResumeDemandesClient(client,
                            rs.getInt("NB_ATTENTE"), rs.getInt("NB_CONFIRMEES"),
                            rs.getTimestamp("PLUS_ANCIENNE")));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du résumé des demandes", e);
        }
        return resumes;
    }

    private Reservation mapResultSetToReservation(ResultSet rs) throws SQLException {
        Medicament medicament = medicamentDAO.trouverParId(rs.getInt("IDMED"));
        Client client = clientDAO.trouverParId(rs.getInt("IDCL"));

        Reservation reservation = new Reservation(medicament, client, rs.getInt("QUANTITE"));
        reservation.setIdReservation(rs.getInt("IDRES"));
        reservation.setIdLot(rs.getInt("IDLOT"));
        reservation.setDateReservation(rs.getTimestamp("DATERES"));
        reservation.setStatut(rs.getString("STATUT"));
        int idOrdonnance = rs.getInt("IDORD");
        if (!rs.wasNull()) {
            reservation.setIdOrdonnance(idOrdonnance);
        }
        return reservation;
    }
}

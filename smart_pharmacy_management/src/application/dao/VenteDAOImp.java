package application.dao;

import application.dao.impl.VenteDAO;
import application.exception.DAOException;
import application.model.*;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VenteDAOImp implements VenteDAO {

    private static final String SELECT_VENTES =
            "SELECT v.IDVENT, v.DATEVENTE, v.MONTANTTOTAL, "
                    + "c.IDCL, c.ADRESSE, "
                    + "cu.IDUTIL AS CL_IDUTIL, cu.PRENOM AS CL_PRENOM, cu.NOM AS CL_NOM, "
                    + "cu.EMAIL AS CL_EMAIL, cu.TELEPHONE AS CL_TELEPHONE, cu.MOTDEPASS AS CL_MOTDEPASS, "
                    + "p.IDUTIL AS PH_IDUTIL, pu.PRENOM AS PH_PRENOM, pu.NOM AS PH_NOM, "
                    + "pu.EMAIL AS PH_EMAIL, pu.TELEPHONE AS PH_TELEPHONE, pu.MOTDEPASS AS PH_MOTDEPASS, "
                    + "p.NUMEROORDRE, p.DATEEMBAUCHE, p.SUSPENDU, "
                    + "EXISTS (SELECT 1 FROM PAIEMENT pa WHERE pa.IDVENT = v.IDVENT) AS ISSUE_COMMANDE "
                    + "FROM VENTE v "
                    + "JOIN CLIENT c ON v.IDCL = c.IDCL "
                    + "JOIN UTILISATEUR cu ON c.IDUTIL = cu.IDUTIL "
                    + "JOIN PHARMACIEN p ON v.IDUTIL = p.IDUTIL "
                    + "JOIN UTILISATEUR pu ON p.IDUTIL = pu.IDUTIL ";

    private final StockDAOImp stockDAOImp = new StockDAOImp();
    private final ReservationDAOImp reservationDAO = new ReservationDAOImp();
    private final MedicamentDAOImp medicamentDAO = new MedicamentDAOImp();
    private final PaiementDAOImp paiementDAO = new PaiementDAOImp();

    @Override
    public void enregistrerVente(Vente vente, List<DetailVente> lignes, List<Reservation> reservationsATraiter) {
        if (lignes == null || lignes.isEmpty()) {
            throw new DAOException("Une vente doit contenir au moins un médicament.");
        }

        String sqlVente = "INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL) VALUES (?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Section 10 : "Un médicament expiré ne doit pas être vendu."
                // Défense en profondeur : VenteService fait déjà ce contrôle ; ici il est
                // réappliqué dans la transaction, avant la moindre écriture.
                for (DetailVente ligne : lignes) {
                    String nom = ligne.getMedicament() != null
                            ? ligne.getMedicament().getNomMedicament() : "inconnu";
                    java.util.Date expiration = ligne.getMedicament() != null
                            ? ligne.getMedicament().getDateDExpirationMedicament() : null;
                    if (expiration == null
                            || expiration.getTime() < System.currentTimeMillis()) {
                        throw new DAOException("Le médicament " + nom
                                + " est expiré : vente refusée.");
                    }
                }

                // "Montant = Quantité × Prix unitaire" (section 4.6), recalculé ici.
                double montantTotal = 0;
                for (DetailVente ligne : lignes) {
                    double montant = ligne.getQuantiteDetailVente() * ligne.getPrixUnitaire();
                    ligne.setMontantDetailVente(montant);
                    ligne.verifierCoherenceMontant();
                    montantTotal += montant;
                }
                vente.setMontantTotalVente(montantTotal);
                if (vente.getDateVente() == null) {
                    vente.setDateVente(new Date());
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlVente, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, vente.getClient().getIdClient());
                    ps.setInt(2, vente.getPharmacien().getIdUser());
                    ps.setTimestamp(3, new Timestamp(vente.getDateVente().getTime()));
                    ps.setDouble(4, vente.getMontantTotalVente());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) vente.setIdVente(keys.getInt(1));
                    }
                }

                for (DetailVente ligne : lignes) {
                    try (PreparedStatement ps = conn.prepareStatement(sqlDetail, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setInt(1, ligne.getMedicament().getIdMedicament());
                        ps.setInt(2, vente.getIdVente());
                        ps.setInt(3, ligne.getQuantiteDetailVente());
                        ps.setDouble(4, ligne.getPrixUnitaire());
                        ps.setDouble(5, ligne.getMontantDetailVente());
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next()) ligne.setIdDetailVente(keys.getInt(1));
                        }
                    }
                    // Sections 4.5/4.6 : le stock baisse ICI, à l'enregistrement de la vente,
                    // avec trace dans MOUVEMENT. Stock insuffisant => exception => rollback total.
                    stockDAOImp.enregistrerSortieAvecConnexion(
                            conn, ligne.getMedicament().getIdMedicament(), ligne.getQuantiteDetailVente());
                }

                // Clôture des demandes (Vendue / Refusée) dans la même transaction.
                Set<Integer> lotsVendus = new HashSet<>();
                if (reservationsATraiter != null) {
                    for (Reservation reservation : reservationsATraiter) {
                        reservationDAO.cloturerAvecConnexion(conn, reservation, Reservation.STATUT_CONFIRMEE);
                        if (Reservation.STATUT_VENDUE.equals(reservation.getStatut())
                                && reservation.getIdLot() != null) {
                            lotsVendus.add(reservation.getIdLot());
                        }
                    }
                    for (Integer idLot : lotsVendus) {
                        paiementDAO.lierVenteAvecConnexion(conn, idLot, vente.getIdVente());
                    }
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
        String sql = SELECT_VENTES + "WHERE v.IDVENT = ?";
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
        return executerRequeteVentes(SELECT_VENTES + "ORDER BY v.DATEVENTE DESC", null);
    }

    @Override
    public List<Vente> trouverParPharmacien(Integer idPharmacien) {
        return executerRequeteVentes(
                SELECT_VENTES + "WHERE v.IDUTIL = ? ORDER BY v.DATEVENTE DESC", idPharmacien);
    }

    @Override
    public List<Vente> trouverParClient(Integer idClient) {
        return executerRequeteVentes(
                SELECT_VENTES + "WHERE v.IDCL = ? ORDER BY v.DATEVENTE DESC", idClient);
    }

    @Override
    public List<Vente> trouverParPeriode(Date debut, Date fin) {
        String sql = SELECT_VENTES + "WHERE v.DATEVENTE BETWEEN ? AND ? ORDER BY v.DATEVENTE DESC";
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

    @Override
    public List<DetailVente> trouverLignesParVente(Integer idVente) {
        String sql = "SELECT IDDET, IDMED, QUANTITE, PRIXUNITAIRE, MONTANT FROM DETAILVENTE WHERE IDVENT = ?";
        List<DetailVente> lignes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailVente ligne = new DetailVente();
                    ligne.setIdDetailVente(rs.getInt("IDDET"));
                    ligne.setMedicament(medicamentDAO.trouverParId(rs.getInt("IDMED")));
                    ligne.setQuantiteDetailVente(rs.getInt("QUANTITE"));
                    ligne.setPrixUnitaire(rs.getDouble("PRIXUNITAIRE"));
                    ligne.setMontantDetailVente(rs.getDouble("MONTANT"));
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des lignes de vente", e);
        }
        return lignes;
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
        Client client = new Client();
        client.setIdUser(rs.getInt("CL_IDUTIL"));
        client.setIdClient(rs.getInt("IDCL"));
        client.setPrenom(rs.getString("CL_PRENOM"));
        client.setNom(rs.getString("CL_NOM"));
        client.setEmail(rs.getString("CL_EMAIL"));
        client.setTelephone(rs.getString("CL_TELEPHONE"));
        client.setMotDePasse(rs.getString("CL_MOTDEPASS"));
        client.setAdresse(rs.getString("ADRESSE"));

        Pharmacien pharmacien = new Pharmacien();
        pharmacien.setIdUser(rs.getInt("PH_IDUTIL"));
        pharmacien.setPrenom(rs.getString("PH_PRENOM"));
        pharmacien.setNom(rs.getString("PH_NOM"));
        pharmacien.setEmail(rs.getString("PH_EMAIL"));
        pharmacien.setTelephone(rs.getString("PH_TELEPHONE"));
        pharmacien.setMotDePasse(rs.getString("PH_MOTDEPASS"));
        pharmacien.setNumeroOrdre(rs.getString("NUMEROORDRE"));
        pharmacien.setDateDEmbauche(rs.getDate("DATEEMBAUCHE"));
        pharmacien.setSuspendu(rs.getBoolean("SUSPENDU"));

        Vente vente = new Vente(client, rs.getTimestamp("DATEVENTE"), rs.getDouble("MONTANTTOTAL"));
        vente.setIdVente(rs.getInt("IDVENT"));
        vente.setPharmacien(pharmacien);
        vente.setIssueCommande(rs.getBoolean("ISSUE_COMMANDE"));
        return vente;
    }
}
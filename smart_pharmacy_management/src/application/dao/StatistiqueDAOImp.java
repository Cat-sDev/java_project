package application.dao;

import application.dao.impl.StatistiqueDAO;
import application.exception.DAOException;
import application.model.CategorieVente;
import application.model.LigneStock;
import application.model.ProduitVendu;
import application.model.RepartitionVente;
import application.model.ResumeVentes;
import application.model.VenteJournaliere;
import application.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Requêtes de lecture analytique pour le dashboard.
 *
 * Toutes les filtres sur DATEVENTE utilisent une borne semi-ouverte
 * [debut, fin) : le BETWEEN serait faux sur un TIMESTAMP, et
 * DATE(DATEVENTE) = ? empêcherait d'utiliser un index sur la colonne.
 */
public class StatistiqueDAOImp implements StatistiqueDAO {

    @Override
    public double chiffreAffairesDuJour(LocalDate jour) {
        String sql = "SELECT COALESCE(SUM(MONTANTTOTAL), 0) FROM VENTE WHERE DATEVENTE >= ? AND DATEVENTE < ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(jour.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(jour.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0d;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul du chiffre d'affaires du " + jour, e);
        }
    }

    @Override
    public int nombreVentesDuJour(LocalDate jour) {
        String sql = "SELECT COUNT(*) FROM VENTE WHERE DATEVENTE >= ? AND DATEVENTE < ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(jour.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(jour.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des ventes du " + jour, e);
        }
    }

    @Override
    public int nombreClients() {
        String sql = "SELECT COUNT(*) FROM CLIENT";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des clients", e);
        }
    }

    @Override
    public int nombreClientsAcheteurs() {
        String sql = "SELECT COUNT(DISTINCT IDCL) FROM VENTE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des clients acheteurs", e);
        }
    }

    @Override
    public List<VenteJournaliere> ventesParJour(int nombreJours) {
        LocalDate finExcl = LocalDate.now().plusDays(1);
        return ventesParJour(finExcl.minusDays(nombreJours), finExcl);
    }

    @Override
    public List<VenteJournaliere> ventesParJour(LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT DATE(DATEVENTE) AS JOUR, COUNT(*) AS NBVENTES, " +
                "COALESCE(SUM(MONTANTTOTAL), 0) AS CA " +
                "FROM VENTE WHERE DATEVENTE >= ? AND DATEVENTE < ? " +
                "GROUP BY DATE(DATEVENTE) ORDER BY JOUR";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(finExcl.atStartOfDay()));

            List<VenteJournaliere> resultats = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // DATEVENTE est nullable dans le schéma : GROUP BY peut produire un jour NULL.
                    LocalDate jour = rs.getDate("JOUR") != null
                            ? rs.getDate("JOUR").toLocalDate()
                            : debut;
                    resultats.add(new VenteJournaliere(
                            jour, rs.getInt("NBVENTES"), rs.getDouble("CA")));
                }
            }
            return resultats;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du chargement de l'évolution des ventes sur [" + debut + ", " + finExcl + ")", e);
        }
    }

    @Override
    public ResumeVentes resumeVentes(LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT COUNT(*) AS NBVENTES, " +
                "COALESCE(SUM(v.MONTANTTOTAL), 0) AS CA, " +
                "COALESCE(SUM(c.COUT), 0) AS COUT " +
                "FROM VENTE v " +
                "LEFT JOIN (SELECT d.IDVENT, SUM(d.QUANTITE * m.PRIXACHAT) AS COUT " +
                "           FROM DETAILVENTE d " +
                "           JOIN MEDICAMENT m ON m.IDMED = d.IDMED " +
                "           GROUP BY d.IDVENT) c ON c.IDVENT = v.IDVENT " +
                "WHERE v.DATEVENTE >= ? AND v.DATEVENTE < ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(finExcl.atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new ResumeVentes(
                            rs.getDouble("CA"), rs.getInt("NBVENTES"), rs.getDouble("COUT"));
                }
                return new ResumeVentes(0d, 0, 0d);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul des indicateurs de vente sur [" + debut + ", " + finExcl + ")", e);
        }
    }

    @Override
    public List<RepartitionVente> ventesParHeure(LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT HOUR(DATEVENTE) AS CRENEAU, COUNT(*) AS NBVENTES, " +
                "COALESCE(SUM(MONTANTTOTAL), 0) AS CA " +
                "FROM VENTE WHERE DATEVENTE >= ? AND DATEVENTE < ? " +
                "GROUP BY HOUR(DATEVENTE) ORDER BY CRENEAU";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(finExcl.atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                List<RepartitionVente> resultats = new ArrayList<>();
                while (rs.next()) {
                    int heure = rs.getInt("CRENEAU");
                    resultats.add(new RepartitionVente(
                            heure, String.format("%02dh", heure),
                            rs.getInt("NBVENTES"), rs.getDouble("CA")));
                }
                return resultats;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul des ventes par heure sur [" + debut + ", " + finExcl + ")", e);
        }
    }

    @Override
    public List<RepartitionVente> ventesParJourSemaine(LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT WEEKDAY(DATEVENTE) AS JOUR, COUNT(*) AS NBVENTES, " +
                "COALESCE(SUM(MONTANTTOTAL), 0) AS CA " +
                "FROM VENTE WHERE DATEVENTE >= ? AND DATEVENTE < ? " +
                "GROUP BY WEEKDAY(DATEVENTE) ORDER BY JOUR";
        String[] jours = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(finExcl.atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                List<RepartitionVente> resultats = new ArrayList<>();
                while (rs.next()) {
                    int jour = rs.getInt("JOUR");
                    resultats.add(new RepartitionVente(
                            jour, jours[jour], rs.getInt("NBVENTES"), rs.getDouble("CA")));
                }
                return resultats;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul des ventes par jour de la semaine sur [" + debut + ", " + finExcl + ")", e);
        }
    }

    @Override
    public double chiffreAffaires(LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT COALESCE(SUM(MONTANTTOTAL), 0) FROM VENTE WHERE DATEVENTE >= ? AND DATEVENTE < ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(finExcl.atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0d;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul du chiffre d'affaires sur [" + debut + ", " + finExcl + ")", e);
        }
    }

    @Override
    public int nombreVentes(LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT COUNT(*) FROM VENTE WHERE DATEVENTE >= ? AND DATEVENTE < ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(finExcl.atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des ventes sur [" + debut + ", " + finExcl + ")", e);
        }
    }

    @Override
    public List<ProduitVendu> topMedicaments(int limite, LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT m.NOM, SUM(d.QUANTITE) AS NB, COALESCE(SUM(d.MONTANT), 0) AS CA " +
                "FROM DETAILVENTE d " +
                "JOIN MEDICAMENT m ON m.IDMED = d.IDMED " +
                "JOIN VENTE v ON v.IDVENT = d.IDVENT " +
                "WHERE (? IS NULL OR v.DATEVENTE >= ?) AND (? IS NULL OR v.DATEVENTE < ?) " +
                "GROUP BY d.IDMED, m.NOM ORDER BY NB DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fixerBornes(ps, debut, finExcl);
            ps.setInt(5, limite);
            return lireProduits(ps);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du classement des médicaments les plus vendus", e);
        }
    }

    @Override
    public List<ProduitVendu> produitsLesMoinsVendus(int limite, LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT m.NOM, COALESCE(SUM(d.QUANTITE), 0) AS NB, COALESCE(SUM(d.MONTANT), 0) AS CA " +
                // Les conditions de période portent sur la jointure (et non le WHERE)
                // pour conserver les médicaments jamais vendus, comptés à zéro.
                "FROM MEDICAMENT m " +
                "LEFT JOIN DETAILVENTE d ON d.IDMED = m.IDMED " +
                "LEFT JOIN VENTE v ON v.IDVENT = d.IDVENT " +
                "  AND (? IS NULL OR v.DATEVENTE >= ?) AND (? IS NULL OR v.DATEVENTE < ?) " +
                "GROUP BY m.IDMED, m.NOM ORDER BY NB ASC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fixerBornes(ps, debut, finExcl);
            ps.setInt(5, limite);
            return lireProduits(ps);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du classement des médicaments les moins vendus", e);
        }
    }

    @Override
    public List<CategorieVente> ventesParCategorie(LocalDate debut, LocalDate finExcl) {
        String sql = "SELECT c.NOM, SUM(d.QUANTITE) AS NB, COALESCE(SUM(d.MONTANT), 0) AS CA " +
                "FROM DETAILVENTE d " +
                "JOIN MEDICAMENT m ON m.IDMED = d.IDMED " +
                "JOIN CATEGORIE c ON c.IDCAT = m.IDCAT " +
                "JOIN VENTE v ON v.IDVENT = d.IDVENT " +
                "WHERE (? IS NULL OR v.DATEVENTE >= ?) AND (? IS NULL OR v.DATEVENTE < ?) " +
                "GROUP BY c.IDCAT, c.NOM ORDER BY CA DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fixerBornes(ps, debut, finExcl);
            try (ResultSet rs = ps.executeQuery()) {
                List<CategorieVente> resultats = new ArrayList<>();
                while (rs.next()) {
                    resultats.add(new CategorieVente(
                            rs.getString("NOM"), rs.getInt("NB"), rs.getDouble("CA")));
                }
                return resultats;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du calcul des ventes par catégorie", e);
        }
    }

    @Override
    public List<LigneStock> listerStock() {
        String sql = "SELECT m.NOM, s.QUANTIEDISPONIBLE, m.SEUILMINIMAL, " +
                "m.DATEEXPIRATION, m.PRIXACHAT, m.PRIXVENTE " +
                "FROM STOCK s JOIN MEDICAMENT m ON m.IDMED = s.IDMED " +
                "ORDER BY m.NOM";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<LigneStock> resultats = new ArrayList<>();
            while (rs.next()) {
                java.sql.Date expiration = rs.getDate("DATEEXPIRATION");
                resultats.add(new LigneStock(
                        rs.getString("NOM"),
                        rs.getInt("QUANTIEDISPONIBLE"),
                        rs.getInt("SEUILMINIMAL"),
                        expiration == null ? null : expiration.toLocalDate(),
                        rs.getDouble("PRIXACHAT"),
                        rs.getDouble("PRIXVENTE")));
            }
            return resultats;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du chargement du stock pour les statistiques", e);
        }
    }

    /**
     * Borne semi-ouverte [debut, finExcl) ; les bornes nulles (« toutes
     * périodes ») sont posées en tant que paramètres NULL pour le double
     * garde-fou « ? IS NULL OR ... ».
     */
    private void fixerBornes(PreparedStatement ps, LocalDate debut, LocalDate finExcl) throws SQLException {
        ps.setTimestamp(1, debut != null ? Timestamp.valueOf(debut.atStartOfDay()) : null);
        ps.setTimestamp(2, debut != null ? Timestamp.valueOf(debut.atStartOfDay()) : null);
        ps.setTimestamp(3, finExcl != null ? Timestamp.valueOf(finExcl.atStartOfDay()) : null);
        ps.setTimestamp(4, finExcl != null ? Timestamp.valueOf(finExcl.atStartOfDay()) : null);
    }

    private List<ProduitVendu> lireProduits(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<ProduitVendu> resultats = new ArrayList<>();
            while (rs.next()) {
                resultats.add(new ProduitVendu(
                        rs.getString("NOM"), rs.getInt("NB"), rs.getDouble("CA")));
            }
            return resultats;
        }
    }
}

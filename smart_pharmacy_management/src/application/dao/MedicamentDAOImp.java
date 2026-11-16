package application.dao;

import application.dao.impl.MedicamentDAO;
import application.exception.DAOException;
import application.model.Categorie;
import application.model.Fournisseur;
import application.model.Medicament;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAOImp implements MedicamentDAO {

    // Requête de base réutilisée partout : jointure MEDICAMENT + CATEGORIE + FOURNISSEUR
    // pour reconstruire les objets imbriqués Categorie/Fournisseur en une seule requête.
    private static final String SELECT_BASE =
            "SELECT m.IDMED, m.NOM, m.DESCRIPTION, m.PRIXACHAT, m.PRIXVENTE, m.SEUILMINIMAL, " +
                    "       m.DATEEXPIRATION, m.DATEFABRICATION, m.TYPEVENTE, m.IMAGE, " +
                    "       c.IDCAT, c.NOM AS NOMCAT, " +
                    "       f.INFOUR, f.NOMENTREPRISE, f.NOMRESPONSABLE, f.TELEPHONE, f.ADRESSE, f.EMAIL " +
                    "FROM MEDICAMENT m " +
                    "JOIN CATEGORIE c ON m.IDCAT = c.IDCAT " +
                    "JOIN FOURNISSEUR f ON m.INFOUR = f.INFOUR ";

    @Override
    public void ajouter(Medicament medicament) {
        String sql = "INSERT INTO MEDICAMENT (INFOUR, IDCAT, NOM, DESCRIPTION, PRIXACHAT, PRIXVENTE, " +
                "SEUILMINIMAL, DATEEXPIRATION, DATEFABRICATION, TYPEVENTE, IMAGE) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, medicament.getFournisseurMedicament().getIdFournisseur());
            ps.setInt(2, medicament.getCategorieMedicament().getIdCategorie());
            ps.setString(3, medicament.getNomMedicament());
            ps.setString(4, medicament.getDescriptionMedicament());
            ps.setDouble(5, medicament.getPrixDAchatMedicament());
            ps.setDouble(6, medicament.getPrixDeVenteMedicament());
            ps.setInt(7, medicament.getSeuilMinimalMedicament());
            ps.setDate(8, medicament.getDateDExpirationMedicament());
            ps.setDate(9, medicament.getDateDeFabricationMedicament());
            ps.setString(10, medicament.getTypeVente());
            ps.setString(11, medicament.getImage());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    medicament.setIdMedicament(keys.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException(
                    "Données invalides : vérifie que le prix de vente >= prix d'achat, " +
                            "que la date d'expiration est postérieure à la date de fabrication, " +
                            "et que le seuil minimal est > 0.", e);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'ajout du médicament", e);
        }
    }

    @Override
    public void modifier(Medicament medicament) {
        String sql = "UPDATE MEDICAMENT SET INFOUR=?, IDCAT=?, NOM=?, DESCRIPTION=?, PRIXACHAT=?, " +
                "PRIXVENTE=?, SEUILMINIMAL=?, DATEEXPIRATION=?, DATEFABRICATION=?, TYPEVENTE=?, " +
                "IMAGE=? WHERE IDMED=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, medicament.getFournisseurMedicament().getIdFournisseur());
            ps.setInt(2, medicament.getCategorieMedicament().getIdCategorie());
            ps.setString(3, medicament.getNomMedicament());
            ps.setString(4, medicament.getDescriptionMedicament());
            ps.setDouble(5, medicament.getPrixDAchatMedicament());
            ps.setDouble(6, medicament.getPrixDeVenteMedicament());
            ps.setInt(7, medicament.getSeuilMinimalMedicament());
            ps.setDate(8, medicament.getDateDExpirationMedicament());
            ps.setDate(9, medicament.getDateDeFabricationMedicament());
            ps.setString(10, medicament.getTypeVente());
            ps.setString(11, medicament.getImage());
            ps.setInt(12, medicament.getIdMedicament());

            int lignesModifiees = ps.executeUpdate();
            if (lignesModifiees == 0) {
                throw new DAOException("Aucun médicament trouvé avec l'id " + medicament.getIdMedicament());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException(
                    "Données invalides : vérifie les contraintes de prix, de date et de seuil minimal.", e);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la modification du médicament", e);
        }
    }
    @Override
    public void supprimer(Integer idMedicament) {
        String sql = "DELETE FROM MEDICAMENT WHERE IDMED = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMedicament);
            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            // FK_POSSEDE (STOCK), FK_CONSERVE (DETAILVENTE) ou FK_RESERVER (RESERVATION)
            // référencent ce médicament avec "on delete restrict".
            throw new DAOException(
                    "Impossible de supprimer ce médicament : il est référencé dans le stock, " +
                            "des ventes ou des réservations.", e);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la suppression du médicament", e);
        }
    }

    @Override
    public Medicament trouverParId(Integer idMedicament) {
        String sql = SELECT_BASE + "WHERE m.IDMED = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idMedicament);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToMedicament(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du médicament par id", e);
        }
    }


    public List<Medicament> trouverTous() {
        return executerRequeteListe(SELECT_BASE + "ORDER BY m.NOM", null);
    }

    @Override
    public List<Medicament> rechercherParNom(String motCle) {
        return executerRequeteListe(SELECT_BASE + "WHERE m.NOM LIKE ?", "%" + motCle + "%");
    }


    public List<Medicament> rechercheParCategorie(Integer idCategorie) {
        return executerRequeteListeInt(SELECT_BASE + "WHERE m.IDCAT = ?", idCategorie);
    }

    @Override
    public List<Medicament> trouverAvantExpirationNonExpiree(Date dateLimite) {
        String sql = SELECT_BASE + "WHERE m.DATEEXPIRATION >= CURDATE() AND m.DATEEXPIRATION < ? "
                + "ORDER BY m.DATEEXPIRATION";

        List<Medicament> medicaments = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, dateLimite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    medicaments.add(mapResultSetToMedicament(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche des médicaments proches de l'expiration", e);
        }
        return medicaments;
    }

    // Section 7 : filtre "Expirés" — produits dont la date d'expiration est déjà passée.
    @Override
    public List<Medicament> trouverExpires() {
        return executerRequeteListe(
                SELECT_BASE + "WHERE m.DATEEXPIRATION < CURDATE() ORDER BY m.DATEEXPIRATION", null);
    }

    @Override
    public int compterMedicaments() {
        String sql = "SELECT COUNT(*) FROM MEDICAMENT";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DAOException("Erreur lors du comptage des médicaments", e);
        }
    }

    @Override
    public List<Medicament> rechercheParFournisseur(Integer idFournisseur) {
        return executerRequeteListeInt(SELECT_BASE + "WHERE m.INFOUR = ?", idFournisseur);
    }

    /**
     * Le classement porte sur les ventes des 90 derniers jours : les produits
     * saisonniers ou récemment populaires remontent, sans exclure les produits
     * jamais vendus (LEFT JOIN), qui restent proposés en complément.
     */
    @Override
    public List<Medicament> trouverPlusVendus(int limite) {
        if (limite <= 0) {
            return new ArrayList<>();
        }
        String sql = SELECT_BASE
                + "LEFT JOIN ("
                + "  SELECT d.IDMED, SUM(d.QUANTITE) AS VENDUS "
                + "  FROM DETAILVENTE d "
                + "  JOIN VENTE v ON v.IDVENT = d.IDVENT "
                + "  WHERE v.DATEVENTE >= DATE_SUB(CURDATE(), INTERVAL 90 DAY) "
                + "  GROUP BY d.IDMED"
                + ") ventes ON ventes.IDMED = m.IDMED "
                + "ORDER BY COALESCE(ventes.VENDUS, 0) DESC, m.NOM LIMIT ?";

        List<Medicament> medicaments = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    medicaments.add(mapResultSetToMedicament(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche des médicaments les plus vendus", e);
        }
        return medicaments;
    }

    // --- Méthodes utilitaires privées, pour éviter de dupliquer la boucle de lecture ---

    private List<Medicament> executerRequeteListe(String sql, String parametreTexte) {
        List<Medicament> medicaments = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (parametreTexte != null) {
                ps.setString(1, parametreTexte);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    medicaments.add(mapResultSetToMedicament(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des médicaments", e);
        }
        return medicaments;
    }

    private List<Medicament> executerRequeteListeInt(String sql, Integer parametreId) {
        List<Medicament> medicaments = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, parametreId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    medicaments.add(mapResultSetToMedicament(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des médicaments", e);
        }
        return medicaments;
    }

    // Visible par le package : StockDAOImp réutilise ce mapping pour construire
    // un médicament dans une jointure (évite une requête par ligne de stock).
    static Medicament mapResultSetToMedicament(ResultSet rs) throws SQLException {
        Categorie categorie = new Categorie(rs.getInt("IDCAT"), rs.getString("NOMCAT"));

        Fournisseur fournisseur = new Fournisseur(
                rs.getInt("INFOUR"),
                rs.getString("NOMENTREPRISE"),
                rs.getString("NOMRESPONSABLE"),
                rs.getString("TELEPHONE"),
                rs.getString("EMAIL"),
                rs.getString("ADRESSE")
        );

        return new Medicament(
                rs.getInt("IDMED"),
                rs.getString("NOM"),
                categorie,
                rs.getString("DESCRIPTION"),
                rs.getDouble("PRIXACHAT"),
                rs.getDouble("PRIXVENTE"),
                rs.getInt("SEUILMINIMAL"),
                rs.getDate("DATEEXPIRATION"),
                rs.getDate("DATEFABRICATION"),
                fournisseur,
                rs.getString("TYPEVENTE"),
                rs.getString("IMAGE")
        );
    }
}
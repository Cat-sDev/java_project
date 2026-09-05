package application.dao;

import application.dao.impl.CategorieDAO;
import application.exception.DAOException;
import application.model.Categorie;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAOImp implements CategorieDAO {

    @Override
    public void ajouter(Categorie categorie) {
        String sql = "INSERT INTO CATEGORIE (NOM) VALUES (?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, categorie.getNomCategorie());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    categorie.setIdCategorie(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'ajout de la catégorie", e);
        }
    }

    @Override
    public void modifier(Categorie categorie) {
        String sql = "UPDATE CATEGORIE SET NOM = ? WHERE IDCAT = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, categorie.getNomCategorie());
            ps.setInt(2, categorie.getIdCategorie());
            int lignesModifiees = ps.executeUpdate();

            if (lignesModifiees == 0) {
                throw new DAOException("Aucune catégorie trouvée avec l'id " + categorie.getIdCategorie());
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la modification de la catégorie", e);
        }
    }

    @Override
    public void supprimer(Integer idCategorie) {
        String sql = "DELETE FROM CATEGORIE WHERE IDCAT = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCategorie);
            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            // Déclenché par FK_CLASSE (on delete restrict) si des médicaments
            // utilisent encore cette catégorie.
            throw new DAOException(
                    "Impossible de supprimer cette catégorie : des médicaments y sont encore rattachés.", e);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la suppression de la catégorie", e);
        }
    }

    @Override
    public Categorie trouverParId(Integer idCategorie) {
        String sql = "SELECT IDCAT, NOM FROM CATEGORIE WHERE IDCAT = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCategorie);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToCategorie(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de la catégorie par id", e);
        }
    }

    @Override
    public List<Categorie> trouverTous() {
        String sql = "SELECT IDCAT, NOM FROM CATEGORIE ORDER BY NOM";

        List<Categorie> categories = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapResultSetToCategorie(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des catégories", e);
        }
        return categories;
    }

    private Categorie mapResultSetToCategorie(ResultSet rs) throws SQLException {
        return new Categorie(rs.getInt("IDCAT"), rs.getString("NOM"));
    }
}
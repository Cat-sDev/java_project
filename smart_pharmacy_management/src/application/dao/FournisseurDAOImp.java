package application.dao;

import application.dao.impl.FournisseurDAO;
import application.exception.DAOException;
import application.model.Fournisseur;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAOImp implements FournisseurDAO {

    @Override
    public void ajouter (Fournisseur fournisseur) {
        String sql = "INSERT INTO FOURNISSEUR (NOMENTREPRISE, NOMRESPONSABLE, TELEPHONE, ADRESSE, EMAIL) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, fournisseur.getNomEntrepriseFournisseur());
            ps.setString(2, fournisseur.getNomResponsableFournisseur());
            ps.setString(3, fournisseur.getTelephoneFournisseur());
            ps.setString(4, fournisseur.getAdresseFournisseur());
            ps.setString(5, fournisseur.getEmailFournisseur());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    fournisseur.setIdFournisseur(keys.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException("Un fournisseur avec cet email existe déjà.", e);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de l'ajout du fournisseur", e);
        }
    }

    @Override
    public void modifier (Fournisseur fournisseur) {
        String sql = "UPDATE FOURNISSEUR SET NOMENTREPRISE=?, NOMRESPONSABLE=?, TELEPHONE=?, ADRESSE=?, EMAIL=? " +
                "WHERE INFOUR=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fournisseur.getNomEntrepriseFournisseur());
            ps.setString(2, fournisseur.getNomResponsableFournisseur());
            ps.setString(3, fournisseur.getTelephoneFournisseur());
            ps.setString(4, fournisseur.getAdresseFournisseur());
            ps.setString(5, fournisseur.getEmailFournisseur());
            ps.setInt(6, fournisseur.getIdFournisseur());

            int lignesModifiees = ps.executeUpdate();
            if (lignesModifiees == 0) {
                throw new DAOException("Aucun fournisseur trouvé avec l'id " + fournisseur.getIdFournisseur());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DAOException("Un fournisseur avec cet email existe déjà.", e);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la modification du fournisseur", e);
        }
    }

    @Override
    public void supprimer (Integer id) {
        String sql = "DELETE FROM FOURNISSEUR WHERE INFOUR = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id); //id fournisseur
            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {
            // FK_FOURNIT (on delete restrict) : des médicaments utilisent encore ce fournisseur.
            throw new DAOException(
                    "Impossible de supprimer ce fournisseur : des médicaments lui sont encore rattachés.", e);
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la suppression du fournisseur", e);
        }


    }

    @Override
    public Fournisseur trouverParId (Integer idFournisseur) {
        String sql = "SELECT INFOUR, NOMENTREPRISE, NOMRESPONSABLE, TELEPHONE, ADRESSE, EMAIL " +
                "FROM FOURNISSEUR WHERE INFOUR = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idFournisseur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToFournisseur(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du fournisseur par id", e);
        }
    }

    @Override
    public List<Fournisseur> trouverTous() {
        String sql = "SELECT INFOUR, NOMENTREPRISE, NOMRESPONSABLE, TELEPHONE, ADRESSE, EMAIL " +
                "FROM FOURNISSEUR ORDER BY NOMENTREPRISE";

        List<Fournisseur> fournisseurs = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                fournisseurs.add(mapResultSetToFournisseur(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des fournisseurs", e);
        }
        return fournisseurs;
    }

    @Override
    public List<Fournisseur> RechercheParNom(String motCle) {
        String sql = "SELECT INFOUR, NOMENTREPRISE, NOMRESPONSABLE, TELEPHONE, ADRESSE, EMAIL " +
                "FROM FOURNISSEUR WHERE NOMENTREPRISE LIKE ?";

        List<Fournisseur> fournisseurs = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    fournisseurs.add(mapResultSetToFournisseur(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de fournisseurs par nom", e);
        }
        return fournisseurs;
    }

    private Fournisseur mapResultSetToFournisseur(ResultSet rs) throws SQLException {
        return new Fournisseur(
                rs.getInt("INFOUR"),
                rs.getString("NOMENTREPRISE"),
                rs.getString("NOMRESPONSABLE"),
                rs.getString("TELEPHONE"),
                rs.getString("EMAIL"),
                rs.getString("ADRESSE")
        );
    }

}
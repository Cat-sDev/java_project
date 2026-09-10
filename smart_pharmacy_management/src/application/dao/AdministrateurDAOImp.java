package application.dao;

import application.dao.impl.AdministrateurDAO;
import application.exception.DAOException;
import application.model.Administrateur;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdministrateurDAOImp implements AdministrateurDAO {

    @Override
    public Administrateur trouverParId(Integer idUtilisateur) {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS " +
                "FROM ADMINISTRATEUR a JOIN UTILISATEUR u ON a.IDUTIL = u.IDUTIL WHERE a.IDUTIL = ?";
        // Remarque : si tu ajoutes dateDerniereSupervision au modèle,
        // il faudra ajouter "a.DATEDERNIERSUPERVISION" au SELECT ci-dessus.

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToAdministrateur(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de l'administrateur par id", e);
        }
    }

    @Override
    public List<Administrateur> trouverTous() {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS " +
                "FROM ADMINISTRATEUR a JOIN UTILISATEUR u ON a.IDUTIL = u.IDUTIL";

        List<Administrateur> administrateurs = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                administrateurs.add(mapResultSetToAdministrateur(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des administrateurs", e);
        }
        return administrateurs;
    }

    private Administrateur mapResultSetToAdministrateur(ResultSet rs) throws SQLException {
        Administrateur admin = new Administrateur();
        admin.setIdUser(rs.getInt("IDUTIL"));
        admin.setPrenom(rs.getString("PRENOM"));
        admin.setNom(rs.getString("NOM"));
        admin.setEmail(rs.getString("EMAIL"));
        admin.setTelephone(rs.getString("TELEPHONE"));
        admin.setMotDePasse(rs.getString("MOTDEPASS"));
        return admin;
    }
}
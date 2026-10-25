package application.dao;

import application.dao.impl.PharmacienDAO;
import application.exception.DAOException;
import application.model.Pharmacien;
import application.util.DatabaseConnection;
import application.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PharmacienDAOImp implements PharmacienDAO {

    @Override
    public void ajouter(Pharmacien pharmacien) {
        String sqlUtilisateur = "INSERT INTO UTILISATEUR (PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS) VALUES (?, ?, ?, ?, ?)";
        String sqlPharmacien = "INSERT INTO PHARMACIEN (IDUTIL, NUMEROORDRE, DATEEMBAUCHE) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlUtilisateur, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, pharmacien.getPrenom());
                    ps.setString(2, pharmacien.getNom());
                    ps.setString(3, pharmacien.getEmail());
                    ps.setString(4, pharmacien.getTelephone());
                    ps.setString(5, PasswordUtil.hacher(pharmacien.getMotDePasse()));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) pharmacien.setIdUser(keys.getInt(1));
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlPharmacien)) {
                    ps.setInt(1, pharmacien.getIdUser());
                    ps.setString(2, pharmacien.getNumeroOrdre());
                    ps.setDate(3, new java.sql.Date(pharmacien.getDateDEmbauche().getTime()));
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                conn.rollback();
                throw new DAOException("Un utilisateur avec cet email existe déjà.", e);
            } catch (SQLException e) {
                conn.rollback();
                throw new DAOException("Erreur lors de l'ajout du pharmacien", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de l'ajout du pharmacien", e);
        }
    }

    @Override
    public void modifier(Pharmacien pharmacien) {
        String sqlUtilisateur = "UPDATE UTILISATEUR SET PRENOM=?, NOM=?, EMAIL=?, TELEPHONE=? WHERE IDUTIL=?";
        String sqlPharmacien = "UPDATE PHARMACIEN SET NUMEROORDRE=?, DATEEMBAUCHE=? WHERE IDUTIL=?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlUtilisateur)) {
                    ps.setString(1, pharmacien.getPrenom());
                    ps.setString(2, pharmacien.getNom());
                    ps.setString(3, pharmacien.getEmail());
                    ps.setString(4, pharmacien.getTelephone());
                    ps.setInt(5, pharmacien.getIdUser());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlPharmacien)) {
                    ps.setString(1, pharmacien.getNumeroOrdre());
                    ps.setDate(2, new java.sql.Date(pharmacien.getDateDEmbauche().getTime()));
                    ps.setInt(3, pharmacien.getIdUser());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DAOException("Erreur lors de la modification du pharmacien", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de la modification du pharmacien", e);
        }
    }

    @Override
    public void supprimer(Integer idUtilisateur) {
        String sqlPharmacien = "DELETE FROM PHARMACIEN WHERE IDUTIL=?";
        String sqlUtilisateur = "DELETE FROM UTILISATEUR WHERE IDUTIL=?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlPharmacien)) {
                    ps.setInt(1, idUtilisateur);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlUtilisateur)) {
                    ps.setInt(1, idUtilisateur);
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                conn.rollback();
                throw new DAOException("Impossible de supprimer ce pharmacien : il a déjà enregistré des ventes.", e);
            } catch (SQLException e) {
                conn.rollback();
                throw new DAOException("Erreur lors de la suppression du pharmacien", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de la suppression du pharmacien", e);
        }
    }

    @Override
    public void modifierSuspension(Integer idUtilisateur, boolean suspendu) {
        String sql = "UPDATE PHARMACIEN SET SUSPENDU = ? WHERE IDUTIL = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, suspendu);
            ps.setInt(2, idUtilisateur);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Pharmacien introuvable.");
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la modification de la suspension du pharmacien", e);
        }
    }

    @Override
    public Pharmacien trouverParId(Integer idUtilisateur) {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, p.NUMEROORDRE, p.DATEEMBAUCHE, p.SUSPENDU " +
                "FROM PHARMACIEN p JOIN UTILISATEUR u ON p.IDUTIL = u.IDUTIL WHERE p.IDUTIL = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToPharmacien(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du pharmacien par id", e);
        }
    }

    @Override
    public List<Pharmacien> trouverTous() {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, p.NUMEROORDRE, p.DATEEMBAUCHE, p.SUSPENDU " +
                "FROM PHARMACIEN p JOIN UTILISATEUR u ON p.IDUTIL = u.IDUTIL";
        List<Pharmacien> pharmaciens = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) pharmaciens.add(mapResultSetToPharmacien(rs));
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des pharmaciens", e);
        }
        return pharmaciens;
    }

    @Override
    public List<Pharmacien> rechercherParNom(String motCle) {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, p.NUMEROORDRE, p.DATEEMBAUCHE, p.SUSPENDU " +
                "FROM PHARMACIEN p JOIN UTILISATEUR u ON p.IDUTIL = u.IDUTIL WHERE u.NOM LIKE ? OR u.PRENOM LIKE ?";
        List<Pharmacien> pharmaciens = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + motCle + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) pharmaciens.add(mapResultSetToPharmacien(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de pharmaciens par nom", e);
        }
        return pharmaciens;
    }

    private Pharmacien mapResultSetToPharmacien(ResultSet rs) throws SQLException {
        Pharmacien pharmacien = new Pharmacien();
        pharmacien.setIdUser(rs.getInt("IDUTIL"));
        pharmacien.setPrenom(rs.getString("PRENOM"));
        pharmacien.setNom(rs.getString("NOM"));
        pharmacien.setEmail(rs.getString("EMAIL"));
        pharmacien.setTelephone(rs.getString("TELEPHONE"));
        pharmacien.setMotDePasse(rs.getString("MOTDEPASS"));
        pharmacien.setNumeroOrdre(rs.getString("NUMEROORDRE"));
        pharmacien.setDateDEmbauche(rs.getDate("DATEEMBAUCHE"));
        pharmacien.setSuspendu(rs.getBoolean("SUSPENDU"));
        return pharmacien;
    }
}
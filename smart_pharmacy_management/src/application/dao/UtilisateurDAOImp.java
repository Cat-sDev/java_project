package application.dao;

import application.dao.impl.UtilisateurDAO;
import application.exception.DAOException;
import application.model.*;
import application.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAOImp implements UtilisateurDAO {

    @Override
    public Utilisateur trouverParId(Integer id) {
        return chargerUtilisateur("IDUTIL", id);
    }

    @Override
    public Utilisateur trouverParEmail(String email) {
        return chargerUtilisateur("EMAIL", email);
    }

    @Override
    public List<Utilisateur> trouverTous() {
        String sql = "SELECT IDUTIL FROM UTILISATEUR";
        List<Utilisateur> utilisateurs = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                utilisateurs.add(trouverParId(rs.getInt("IDUTIL")));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des utilisateurs", e);
        }
        return utilisateurs;
    }

    private Utilisateur chargerUtilisateur(String colonne, Object valeur) {
        String sql = "SELECT IDUTIL, PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS FROM UTILISATEUR WHERE " + colonne + " = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (valeur instanceof Integer) ps.setInt(1, (Integer) valeur);
            else ps.setString(1, (String) valeur);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return construireUtilisateurSelonRole(rs, conn);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de l'utilisateur", e);
        }
    }

    private Utilisateur construireUtilisateurSelonRole(ResultSet rsBase, Connection conn) throws SQLException {
        int idUtil = rsBase.getInt("IDUTIL");

        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM ADMINISTRATEUR WHERE IDUTIL = ?")) {
            ps.setInt(1, idUtil);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Administrateur admin = new Administrateur();
                    remplirChampsCommuns(admin, rsBase);
                    return admin;
                }
            }
        }

        try (PreparedStatement ps = conn.prepareStatement("SELECT NUMEROORDRE, DATEEMBAUCHE, SUSPENDU FROM PHARMACIEN WHERE IDUTIL = ?")) {
            ps.setInt(1, idUtil);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pharmacien pharmacien = new Pharmacien();
                    remplirChampsCommuns(pharmacien, rsBase);
                    pharmacien.setNumeroOrdre(rs.getString("NUMEROORDRE"));
                    pharmacien.setDateDEmbauche(rs.getDate("DATEEMBAUCHE"));
                    pharmacien.setSuspendu(rs.getBoolean("SUSPENDU"));
                    return pharmacien;
                }
            }
        }

        try (PreparedStatement ps = conn.prepareStatement("SELECT IDCL, ADRESSE, SUSPENDU FROM CLIENT WHERE IDUTIL = ?")) {
            ps.setInt(1, idUtil);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Client client = new Client();
                    remplirChampsCommuns(client, rsBase);
                    client.setIdClient(rs.getInt("IDCL"));
                    client.setAdresse(rs.getString("ADRESSE"));
                    client.setSuspendu(rs.getBoolean("SUSPENDU"));
                    return client;
                }
            }
        }

        throw new DAOException(
                "Incohérence de données : utilisateur id " + idUtil + " absent de ADMINISTRATEUR/PHARMACIEN/CLIENT.");
    }

    private void remplirChampsCommuns(Utilisateur u, ResultSet rs) throws SQLException {
        u.setIdUser(rs.getInt("IDUTIL"));
        u.setPrenom(rs.getString("PRENOM"));
        u.setNom(rs.getString("NOM"));
        u.setEmail(rs.getString("EMAIL"));
        u.setTelephone(rs.getString("TELEPHONE"));
        u.setMotDePasse(rs.getString("MOTDEPASS"));
    }

    @Override
    public void mettreAJourMotDePasse(Integer idUtil, String motDePasseHache) {
        String sql = "UPDATE UTILISATEUR SET MOTDEPASS = ? WHERE IDUTIL = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, motDePasseHache);
            ps.setInt(2, idUtil);
            int lignes = ps.executeUpdate();
            if (lignes == 0) {
                throw new DAOException("Aucun utilisateur trouvé pour l'identifiant " + idUtil);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la mise à jour du mot de passe", e);
        }
    }
}
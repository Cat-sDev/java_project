package application.dao;

import application.util.DatabaseConnection;
import impl.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAOImp implements UtilisateurDAO {

    public Utilisateur authentifier(String email, String motDePasseHache) throws Exception {
        String sql = "SELECT IDUTIL, PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS FROM UTILISATEUR WHERE EMAIL = ? AND MOTDEPASS = ?";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, motDePasseHache);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilisateur u = mapper(rs);
                    u.setRole(determinerRole(cn, u.getIdUtil()));
                    if (u.getRole() == null) {
                        return null;
                    }
                    return u;
                }
            }
        }
        return null;
    }

    @Override
    public void creerUtilisateur(Utilisateur utilisateur, String numeroOrdreSiPharmacien) throws Exception {
        String sqlUtilisateur = "INSERT INTO UTILISATEUR (PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS) VALUES (?, ?, ?, ?, ?)";

        Connection cn = null;
        try {
            cn = DatabaseConnection.getConnection();
            cn.setAutoCommit(false);

            int idGenere;
            try (PreparedStatement ps = cn.prepareStatement(sqlUtilisateur, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, utilisateur.getPrenom());
                ps.setString(2, utilisateur.getNom());
                ps.setString(3, utilisateur.getEmail());
                ps.setString(4, utilisateur.getTelephone());
                ps.setString(5, utilisateur.getMotDePasse());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenere = rs.getInt(1);
                    } else {
                        throw new Exception("Impossible de récupérer l'IDUTIL généré.");
                    }
                }
            }

            if (Utilisateur.ROLE_ADMINISTRATEUR.equals(utilisateur.getRole())) {
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO ADMINISTRATEUR (IDUTIL, DATEDERNIERSUPERVISION) VALUES (?, NOW())")) {
                    ps.setInt(1, idGenere);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO PHARMACIEN (IDUTIL, NUMEROORDRE, DATEEMBAUCHE) VALUES (?, ?, CURDATE())")) {
                    ps.setInt(1, idGenere);
                    ps.setString(2, numeroOrdreSiPharmacien);
                    ps.executeUpdate();
                }
            }

            cn.commit();
            utilisateur.setIdUtil(idGenere);

        } catch (Exception e) {
            if (cn != null) cn.rollback();
            throw e;
        } finally {
            if (cn != null) {
                cn.setAutoCommit(true);
                cn.close();
            }
        }
    }

    @Override
    public void modifier(Utilisateur utilisateur) throws Exception {
        String sql = "UPDATE UTILISATEUR SET PRENOM=?, NOM=?, EMAIL=?, TELEPHONE=? WHERE IDUTIL=?";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, utilisateur.getPrenom());
            ps.setString(2, utilisateur.getNom());
            ps.setString(3, utilisateur.getEmail());
            ps.setString(4, utilisateur.getTelephone());
            ps.setInt(5, utilisateur.getIdUtil());
            ps.executeUpdate();
        }
    }

    public void supprimer(int idUtil) throws Exception {
        try (Connection cn = DatabaseConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM PHARMACIEN WHERE IDUTIL = ?")) {
                    ps.setInt(1, idUtil);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM ADMINISTRATEUR WHERE IDUTIL = ?")) {
                    ps.setInt(1, idUtil);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = cn.prepareStatement("DELETE FROM UTILISATEUR WHERE IDUTIL = ?")) {
                    ps.setInt(1, idUtil);
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (Exception e) {
                cn.rollback();
                throw e;
            }
        }
    }

    @Override
    public Utilisateur rechercherParId(int idUtil) throws Exception {
        String sql = "SELECT IDUTIL, PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS FROM UTILISATEUR WHERE IDUTIL = ?";
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idUtil);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilisateur u = mapper(rs);
                    u.setRole(determinerRole(cn, u.getIdUtil()));
                    return u;
                }
            }
        }
        return null;
    }

    @Override
    public List<Utilisateur> listerTous() throws Exception {
        String sql = "SELECT IDUTIL, PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS FROM UTILISATEUR";
        List<Utilisateur> resultats = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Utilisateur u = mapper(rs);
                u.setRole(determinerRole(cn, u.getIdUtil()));
                resultats.add(u);
            }
        }
        return resultats;
    }

    private String determinerRole(Connection cn, int idUtil) throws Exception {
        try (PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM ADMINISTRATEUR WHERE IDUTIL = ?")) {
            ps.setInt(1, idUtil);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Utilisateur.ROLE_ADMINISTRATEUR;
            }
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM PHARMACIEN WHERE IDUTIL = ?")) {
            ps.setInt(1, idUtil);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Utilisateur.ROLE_PHARMACIEN;
            }
        }
        return null;
    }

    private Utilisateur mapper(ResultSet rs) throws Exception {
        Utilisateur u = new Utilisateur();
        u.setIdUtil(rs.getInt("IDUTIL"));
        u.setPrenom(rs.getString("PRENOM"));
        u.setNom(rs.getString("NOM"));
        u.setEmail(rs.getString("EMAIL"));
        u.setTelephone(rs.getString("TELEPHONE"));
        u.setMotDePasse(rs.getString("MOTDEPASS"));
        return u;
    }
}
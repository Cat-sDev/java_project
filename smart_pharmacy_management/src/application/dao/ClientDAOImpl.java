package application.dao;

import application.dao.impl.ClientDAO;
import application.exception.DAOException;
import application.model.Client;
import application.util.DatabaseConnection;
import application.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAOImpl implements ClientDAO {

    @Override
    public void ajouter(Client client) {
        String sqlUtilisateur =
                "INSERT INTO UTILISATEUR (PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS) VALUES (?, ?, ?, ?, ?)";
        String sqlClient =
                "INSERT INTO CLIENT (IDUTIL, ADRESSE) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // on désactive l'auto-commit : les deux INSERT doivent réussir ensemble
            try {
                // 1) Insertion dans UTILISATEUR, on récupère l'IDUTIL généré
                try (PreparedStatement ps = conn.prepareStatement(sqlUtilisateur, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, client.getPrenom());
                    ps.setString(2, client.getNom());
                    ps.setString(3, client.getEmail());
                    ps.setString(4, client.getTelephone());
                    if (client.getMotDePasse() == null || client.getMotDePasse().isBlank()) {
                        ps.setNull(5, Types.VARCHAR);
                    } else {
                        ps.setString(5, PasswordUtil.hacher(client.getMotDePasse()));
                    }
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            client.setIdUser(keys.getInt(1));
                        }
                    }
                }

                // 2) Insertion dans CLIENT avec l'IDUTIL obtenu
                try (PreparedStatement ps = conn.prepareStatement(sqlClient, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, client.getIdUser());
                    ps.setString(2, client.getAdresse());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            client.setIdClient(keys.getInt(1));
                        }
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback(); // si une des deux insertions échoue, on annule tout
                throw new DAOException("Erreur lors de l'ajout du client", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de l'ajout du client", e);
        }
    }

    @Override
    public void modifier(Client client) {
        String sqlUtilisateur =
                "UPDATE UTILISATEUR SET PRENOM=?, NOM=?, EMAIL=?, TELEPHONE=? WHERE IDUTIL=?";
        String sqlClient =
                "UPDATE CLIENT SET ADRESSE=? WHERE IDCL=?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sqlUtilisateur)) {
                    ps.setString(1, client.getPrenom());
                    ps.setString(2, client.getNom());
                    ps.setString(3, client.getEmail());
                    ps.setString(4, client.getTelephone());
                    ps.setInt(5, client.getIdUser());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(sqlClient)) {
                    ps.setString(1, client.getAdresse());
                    ps.setInt(2, client.getIdClient());
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw new DAOException("Erreur lors de la modification du client", e);
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur de connexion lors de la modification du client", e);
        }
    }

    @Override
    public void modifierSuspension(Integer idClient, boolean suspendu) {
        String sql = "UPDATE CLIENT SET SUSPENDU = ? WHERE IDCL = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, suspendu);
            ps.setInt(2, idClient);
            if (ps.executeUpdate() == 0) {
                throw new DAOException("Client introuvable.");
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la modification de la suspension du client", e);
        }
    }

    @Override
    public Client trouverParId(Integer idClient) {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, c.IDCL, c.ADRESSE, c.SUSPENDU " +
                "FROM CLIENT c JOIN UTILISATEUR u ON c.IDUTIL = u.IDUTIL WHERE c.IDCL = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToClient(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du client par id", e);
        }
    }

    @Override
    public Client trouverParTelephone(String telephone) {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, c.IDCL, c.ADRESSE, c.SUSPENDU " +
                "FROM CLIENT c JOIN UTILISATEUR u ON c.IDUTIL = u.IDUTIL " +
                "WHERE REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(u.TELEPHONE, ' ', ''), '-', ''), '.', ''), '(', ''), ')', '') = ? " +
                "LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, telephone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapResultSetToClient(rs) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche du client par téléphone", e);
        }
    }

    @Override
    public List<Client> trouverTous() {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, c.IDCL, c.ADRESSE, c.SUSPENDU " +
                "FROM CLIENT c JOIN UTILISATEUR u ON c.IDUTIL = u.IDUTIL";

        List<Client> clients = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la récupération des clients", e);
        }
        return clients;
    }

    @Override
    public List<Client> rechercherParNom(String motCle) {
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, c.IDCL, c.ADRESSE, c.SUSPENDU " +
                "FROM CLIENT c JOIN UTILISATEUR u ON c.IDUTIL = u.IDUTIL " +
                "WHERE u.NOM LIKE ? OR u.PRENOM LIKE ?";

        List<Client> clients = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + motCle + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clients.add(mapResultSetToClient(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche de clients par nom", e);
        }
        return clients;
    }

    @Override
    public List<Client> rechercherClients(String motCle) {
        String recherche = motCle == null ? "" : motCle.trim();
        String pattern = "%" + echapperLike(recherche) + "%";
        String patternTelephone = "%" + echapperLike(normaliserTelephone(recherche)) + "%";
        String sql = "SELECT u.IDUTIL, u.PRENOM, u.NOM, u.EMAIL, u.TELEPHONE, u.MOTDEPASS, c.IDCL, c.ADRESSE, c.SUSPENDU " +
                "FROM CLIENT c JOIN UTILISATEUR u ON c.IDUTIL = u.IDUTIL " +
                "WHERE u.NOM LIKE ? ESCAPE '!' " +
                "OR u.PRENOM LIKE ? ESCAPE '!' " +
                "OR CONCAT(u.PRENOM, ' ', u.NOM) LIKE ? ESCAPE '!' " +
                "OR CONCAT(u.NOM, ' ', u.PRENOM) LIKE ? ESCAPE '!' " +
                "OR REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(u.TELEPHONE, ' ', ''), '-', ''), '.', ''), '(', ''), ')', '') LIKE ? ESCAPE '!' " +
                "OR u.EMAIL LIKE ? ESCAPE '!' " +
                "ORDER BY u.NOM, u.PRENOM LIMIT 20";

        List<Client> clients = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, patternTelephone);
            ps.setString(6, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clients.add(mapResultSetToClient(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erreur lors de la recherche des clients", e);
        }
        return clients;
    }

    private String normaliserTelephone(String telephone) {
        return telephone == null ? "" : telephone.replaceAll("[\\s.()-]", "");
    }

    private String echapperLike(String valeur) {
        return valeur.replace("!", "!!").replace("%", "!%").replace("_", "!_");
    }

    // Méthode privée pour éviter de dupliquer le mapping ResultSet -> Client
    // dans trouverParId, trouverTous et rechercherParNom.
    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client client = new Client();
        client.setIdUser(rs.getInt("IDUTIL"));
        client.setPrenom(rs.getString("PRENOM"));
        client.setNom(rs.getString("NOM"));
        client.setEmail(rs.getString("EMAIL"));
        client.setTelephone(rs.getString("TELEPHONE"));
        client.setMotDePasse(rs.getString("MOTDEPASS"));
        client.setIdClient(rs.getInt("IDCL"));
        client.setAdresse(rs.getString("ADRESSE"));
        client.setSuspendu(rs.getBoolean("SUSPENDU"));
        return client;
    }
}
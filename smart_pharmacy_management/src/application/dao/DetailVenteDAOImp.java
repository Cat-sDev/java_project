package application.dao;

import application.dao.impl.DetailVenteDAO;
import application.model.DetailVente;
import application.model.Medicament;
import application.model.Vente;
import application.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DetailVenteDAOImp implements DetailVenteDAO {

    @Override
    public void ajouter(Connection cn, DetailVente detail) throws Exception {
        String sql = "INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detail.getMedicament().getIdMedicament());
            ps.setInt(2, detail.getVente().getIdVente());
            ps.setInt(3, detail.getQuantiteDetailVente());
            ps.setDouble(4, detail.getPrixUnitaire());
            ps.setDouble(5, detail.getMontantDetailVente());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    detail.setIdDetailVente(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public List<DetailVente> listerParVente(int idVente) throws Exception {
        String sql = "SELECT d.IDDET, d.IDMED, d.IDVENT, d.QUANTITE, d.PRIXUNITAIRE, d.MONTANT, m.NOM AS NOMMED " +
                "FROM DETAILVENTE d JOIN MEDICAMENT m ON d.IDMED = m.IDMED WHERE d.IDVENT = ?";
        List<DetailVente> resultats = new ArrayList<>();
        try (Connection cn = DatabaseConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetailVente d = new DetailVente();
                    d.setIdDetailVente(rs.getInt("IDDET"));

                    Medicament medicament = new Medicament();
                    medicament.setIdMedicament(rs.getInt("IDMED"));
                    medicament.setNomMedicament(rs.getString("NOMMED"));
                    d.setMedicament(medicament);

                    Vente vente = new Vente();
                    vente.setIdVente(rs.getInt("IDVENT"));
                    d.setVente(vente);

                    d.setQuantiteDetailVente(rs.getInt("QUANTITE"));
                    d.setPrixUnitaire(rs.getDouble("PRIXUNITAIRE"));
                    d.setMontantDetailVente(rs.getDouble("MONTANT"));
                    resultats.add(d);
                }
            }
        }
        return resultats;
    }
}
package application.service;

import application.dao.StatistiqueDAO;
import application.dao.StatistiqueDAOImp;
import application.model.DashboardData;
import application.model.ProduitVendu;

import java.util.List;

public class StatistiqueService {

    private final StatistiqueDAO statistiqueDAO = new StatistiqueDAOImp();

    public DashboardData chargerDashboard() throws Exception {
        return statistiqueDAO.chargerDonneesDashboard();
    }

    public double chiffreAffairesDuJour() throws Exception {
        return statistiqueDAO.chiffreAffaires("JOUR");
    }

    public double chiffreAffairesDeLaSemaine() throws Exception {
        return statistiqueDAO.chiffreAffaires("SEMAINE");
    }

    public double chiffreAffairesDuMois() throws Exception {
        return statistiqueDAO.chiffreAffaires("MOIS");
    }

    public int nombreVentes(String periode) throws Exception {
        return statistiqueDAO.nombreVentes(periode);
    }

    public List<ProduitVendu> topMedicamentsVendus(int limite) throws Exception {
        return statistiqueDAO.produitsLesPlusVendus(limite);
    }

    public List<ProduitVendu> medicamentsLesMoinsVendus(int limite) throws Exception {
        return statistiqueDAO.produitsLesMoinsVendus(limite);
    }

    public List<Double> evolutionVentes7Jours() throws Exception {
        return statistiqueDAO.evolutionVentes(7);
    }
}
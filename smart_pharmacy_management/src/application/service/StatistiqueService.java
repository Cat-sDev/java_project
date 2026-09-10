//package application.service;
//
//import application.dao.impl.StatistiqueDAO;
//import application.dao.StatistiqueDAOImp;
//import application.exception.DAOException;
//
//import java.util.List;
//
//public class StatistiqueService {
//
//    private final StatistiqueDAO statistiqueDAO = new StatistiqueDAO();
//
//    public Dashboard chargerDashboard() throws DAOException {
//        return statistiqueDAO.chargerDonneesDashboard();
//    }
//
//    public double chiffreAffairesDuJour() throws DAOException {
//        return statistiqueDAO.chiffreAffaires("JOUR");
//    }
//
//    public double chiffreAffairesDeLaSemaine() throws DAOException {
//        return statistiqueDAO.chiffreAffaires("SEMAINE");
//    }
//
//    public double chiffreAffairesDuMois() throws DAOException {
//        return statistiqueDAO.chiffreAffaires("MOIS");
//    }
//
//    public int nombreVentes(String periode) throws DAOException {
//        return statistiqueDAO.nombreVentes(periode);
//    }
//
//    public List<ProduitVendu> topMedicamentsVendus(int limite) throws DAOException {
//        return statistiqueDAO.produitsLesPlusVendus(limite);
//    }
//
//    public List<ProduitVendu> medicamentsLesMoinsVendus(int limite) throws DAOException {
//        return statistiqueDAO.produitsLesMoinsVendus(limite);
//    }
//
//    public List<Double> evolutionVentes7Jours() throws DAOException {
//        return statistiqueDAO.evolutionVentes(7);
//    }
//}
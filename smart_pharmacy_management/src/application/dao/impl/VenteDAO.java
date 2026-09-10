package application.dao.impl;

import application.model.DetailVente;
import application.model.Vente;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public interface VenteDAO {

    // Crée la VENTE + toutes ses lignes DETAILVENTE, et décrémente le stock —
    // le tout dans UNE seule transaction (voir explication plus bas).
    void enregistrerVente(Vente vente, List<DetailVente> lignes) throws SQLException;

    Vente trouverParId(Integer idVente);

    List<Vente> trouverTous();

    // Historique d'achats d'un client (cahier des charges section 4.7).
    List<Vente> trouverParClient(Integer idClient);

    // Pour les statistiques (section 5.2 : CA du jour/semaine/mois).
    List<Vente> trouverParPeriode(Date debut, Date fin);
}
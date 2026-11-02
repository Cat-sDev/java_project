package application.dao.impl;

import application.model.Paiement;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Timestamp;

public interface PaiementDAO {

    Paiement trouverParLot(Integer idLot);

    Paiement trouverParReference(String reference);

    void creer(Paiement paiement);

    boolean mettreAJourEnAttente(Paiement paiement);

    boolean confirmerSimulation(Integer idPaiement, Timestamp dateConfirmation);

    boolean confirmerEspeces(Integer idPaiement, Integer idPharmacien,
                             Timestamp dateConfirmation);

    int expirerEnAttente(Timestamp maintenant);

    void lierVenteAvecConnexion(Connection conn, Integer idLot, Integer idVente)
            throws SQLException;
}

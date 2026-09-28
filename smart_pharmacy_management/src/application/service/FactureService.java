package application.service;

import application.dao.FactureDAOImp;
import application.dao.impl.FactureDAO;
import application.exception.DAOException;
import application.model.Vente;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.util.List;

public class FactureService {

    private final FactureDAO factureDAO = new FactureDAOImp();
    private final VenteService venteService = new VenteService();

    // venteService.trouverTous() vérifie déjà les droits.
    public List<Vente> trouverToutesLesVentes() {
        return venteService.trouverTous();
    }

    public FactureDetailService obtenirFacturePourVente(Integer idVente) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.ENREGISTRER_VENTE);

        Vente vente = venteService.trouverParId(idVente);
        if (vente == null) {
            throw new DAOException("Vente introuvable.");
        }

        var facture = factureDAO.trouverOuCreerPourVente(idVente, vente.getMontantTotalVente());
        var lignes = venteService.trouverLignes(idVente);
        return new FactureDetailService(facture, vente, lignes);
    }
}
package application.service;

import application.dao.FactureDAOImp;
import application.dao.impl.FactureDAO;
import application.exception.DAOException;
import application.model.Vente;
import application.util.AccessControl;
import application.util.Permission;
import application.util.SessionManager;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class FactureService {

    private final FactureDAO factureDAO = new FactureDAOImp();
    private final VenteService venteService = new VenteService();

    // Nouvelles : ventes dont la facture n'a jamais été imprimée ni exportée en PDF
    // (y compris celles dont la facture n'a pas encore été créée).
    public List<Vente> trouverVentesNouvelles() {
        Set<Integer> editees = idsVentesEditees();
        return venteService.trouverVentesVisibles().stream()
                .filter(v -> !editees.contains(v.getIdVente()))
                .collect(Collectors.toList());
    }

    // Anciennes : ventes dont la facture a déjà été imprimée ou exportée en PDF.
    public List<Vente> trouverVentesAnciennes() {
        Set<Integer> editees = idsVentesEditees();
        return venteService.trouverVentesVisibles().stream()
                .filter(v -> editees.contains(v.getIdVente()))
                .collect(Collectors.toList());
    }

    public FactureDetailService obtenirFacturePourVente(Integer idVente) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_FACTURE);

        Vente vente = venteService.trouverParId(idVente);
        if (vente == null) {
            throw new DAOException("Vente introuvable.");
        }

        var facture = factureDAO.trouverOuCreerPourVente(idVente, vente.getMontantTotalVente());
        var lignes = venteService.trouverLignes(idVente);
        return new FactureDetailService(facture, vente, lignes);
    }

    // À appeler uniquement après une impression ou un export PDF réussi.
    public void marquerEditee(Integer idFacture) {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_FACTURE);
        factureDAO.marquerEditee(idFacture);
    }

    private Set<Integer> idsVentesEditees() {
        AccessControl.exiger(SessionManager.getUtilisateurConnecte(), Permission.CONSULTER_FACTURE);
        return factureDAO.trouverIdsVentesEditees();
    }
}
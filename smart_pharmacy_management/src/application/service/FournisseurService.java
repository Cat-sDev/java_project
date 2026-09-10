package application.service;

import application.dao.FournisseurDAOImp;
import application.dao.MedicamentDAOImp;
import application.dao.impl.FournisseurDAO;
import application.dao.impl.MedicamentDAO;
import application.exception.DAOException;
import application.model.Fournisseur;

import java.util.List;

public class FournisseurService {

    private final FournisseurDAO fournisseurDAO = new FournisseurDAOImp();
    private final MedicamentDAO medicamentDAO = new MedicamentDAOImp();

    public void ajouter(Fournisseur fournisseur) {
        valider(fournisseur);
        fournisseurDAO.ajouter(fournisseur);
    }

    public void modifier(Fournisseur fournisseur) {
        valider(fournisseur);
        if (fournisseur.getIdFournisseur() == null) {
            throw new DAOException("Impossible de modifier un fournisseur sans id.");
        }
        fournisseurDAO.modifier(fournisseur);
    }

    public void supprimer(Integer idFournisseur) {
        fournisseurDAO.supprimer(idFournisseur);
    }

    public Fournisseur trouverParId(Integer idFournisseur) {
        return fournisseurDAO.trouverParId(idFournisseur);
    }

    public List<Fournisseur> trouverTous() {
        return fournisseurDAO.trouverTous();
    }

    public List<Fournisseur> rechercherParNom(String motCle) {
        return fournisseurDAO.RechercheParNom(motCle);
    }

    // Pour la colonne "Produits fournis" — nombre de médicaments liés à ce fournisseur.
    public int compterProduitsFournis(Integer idFournisseur) {
        return medicamentDAO.rechercheParFournisseur(idFournisseur).size();
    }

    private void valider(Fournisseur fournisseur) {
        if (fournisseur.getNomEntrepriseFournisseur() == null
                || fournisseur.getNomEntrepriseFournisseur().isBlank()) {
            throw new DAOException("Le nom de l'entreprise est obligatoire.");
        }
        if (fournisseur.getEmailFournisseur() == null
                || fournisseur.getEmailFournisseur().isBlank()) {
            throw new DAOException("L'email du fournisseur est obligatoire.");
        }
    }
}
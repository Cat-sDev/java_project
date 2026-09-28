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
    private final JournalActiviteService journalActiviteService = new JournalActiviteService();

    public void ajouter(Fournisseur fournisseur) {
        valider(fournisseur);
        fournisseurDAO.ajouter(fournisseur);
        journalActiviteService.enregistrer("Fournisseur ajouté : \"" + fournisseur.getNomEntrepriseFournisseur() + "\"");
    }

    public void modifier(Fournisseur fournisseur) {
        valider(fournisseur);
        if (fournisseur.getIdFournisseur() == null) {
            throw new DAOException("Impossible de modifier un fournisseur sans id.");
        }
        fournisseurDAO.modifier(fournisseur);
        journalActiviteService.enregistrer("Fournisseur modifié : \"" + fournisseur.getNomEntrepriseFournisseur() + "\"");
    }

    public void supprimer(Integer idFournisseur) {
        Fournisseur fournisseur = fournisseurDAO.trouverParId(idFournisseur);
        fournisseurDAO.supprimer(idFournisseur);
        journalActiviteService.enregistrer("Fournisseur supprimé : \""
                + (fournisseur != null ? fournisseur.getNomEntrepriseFournisseur() : "#" + idFournisseur) + "\"");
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
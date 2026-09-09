package application.service;

import application.dao.CategorieDAOImp;
import application.dao.impl.CategorieDAO;
import application.exception.DAOException;
import application.model.Categorie;

import java.util.List;

public class CategorieService {

    private final CategorieDAO categorieDAO = new CategorieDAOImp();

    public void ajouter(Categorie categorie) {
        validerCategorie(categorie);
        categorieDAO.ajouter(categorie);
    }

    public void modifier(Categorie categorie) {
        validerCategorie(categorie);
        if (categorie.getIdCategorie() == null) {
            throw new DAOException("Impossible de modifier une catégorie sans id.");
        }
        categorieDAO.modifier(categorie);
    }

    public void supprimer(Integer idCategorie) {
        categorieDAO.supprimer(idCategorie);
    }

    public Categorie trouverParId(Integer idCategorie) {
        return categorieDAO.trouverParId(idCategorie);
    }

    public List<Categorie> trouverTous() {
        return categorieDAO.trouverTous();
    }


    private void validerCategorie(Categorie categorie) {
        if (categorie.getNomCategorie() == null || categorie.getNomCategorie().isBlank()) {
            throw new DAOException("Le nom de la catégorie est obligatoire.");
        }
    }
}
package application.dao.impl;

import application.model.Categorie;

import java.util.List;

public interface CategorieDAO {

    void ajouter(Categorie categorie);

    void modifier(Categorie categorie);

    void supprimer(Integer idCategorie);

    Categorie trouverParId(Integer idCategorie);

    List<Categorie> trouverTous();
}
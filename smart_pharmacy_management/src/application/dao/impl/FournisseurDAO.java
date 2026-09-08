package application.dao.impl;

import application.model.Fournisseur;

import java.util.List;

public interface FournisseurDAO{
    void ajouter (Fournisseur fournisseur);

    void supprimer (Integer idFournisseur);

    void modifier (Fournisseur fournisseur);

    Fournisseur trouverParId (Integer idFournisseur);

    List<Fournisseur> trouverTous ();

    List<Fournisseur> RechercheParNom(String motCle);
}
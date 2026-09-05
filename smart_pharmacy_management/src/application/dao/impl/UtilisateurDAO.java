package application.dao.impl;

import application.model.Utilisateur;

import java.util.List;

public interface UtilisateurDAO {

    void ajouter (Utilisateur utilisateur);

    void supprimer (Utilisateur utilisateur);

    void modifier (Integer id);

    Utilisateur trouverParId(Integer id);

    Utilisateur trouverParEmail(String email);

    List<Utilisateur> trouverTous();
}
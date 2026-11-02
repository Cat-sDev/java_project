package application.dao.impl;

import application.model.Utilisateur;

import java.util.List;

public interface UtilisateurDAO {

    Utilisateur trouverParId(Integer id);

    Utilisateur trouverParEmail(String email);

    List<Utilisateur> trouverTous();

    void mettreAJourMotDePasse(Integer idUtil, String motDePasseHache);
}
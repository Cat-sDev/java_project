package application.dao;

import application.model.Utilisateur;

public interface AuthDAO<T extends Utilisateur> {
    T authentifier(String email, String motDePasse);
}

package application.dao.impl;

import application.model.Administrateur;

import java.util.List;

public interface AdministrateurDAO {

    Administrateur trouverParId(Integer idUtilisateur);

    List<Administrateur> trouverTous();
}
package application.dao.impl;

import application.model.Medicament;

import java.util.Date;
import java.util.List;

public interface MedicamentDAO {
    void ajouter (Medicament medicament);

    void modifier (Medicament medicament);

    void supprimer (Integer id);

    Medicament trouverParId (Integer idMedicament);

    List<Medicament> touverTous ();

    List<Medicament> rechercherParNom (String nom);

    List<Medicament> rechercheParCategorie (String nomCategorie);

    List<Medicament> trouverAvantExpiration (Date date);
}
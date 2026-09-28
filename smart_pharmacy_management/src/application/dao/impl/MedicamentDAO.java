package application.dao.impl;

import application.model.Medicament;

import java.sql.Date;
import java.util.List;

public interface MedicamentDAO {
    void ajouter (Medicament medicament);

    void modifier (Medicament medicament);

    void supprimer (Integer id);

    Medicament trouverParId (Integer idMedicament);

    List<Medicament> trouverTous ();

    List<Medicament> rechercherParNom (String motCle);

    List<Medicament> rechercheParCategorie (Integer idCategorie);

    List<Medicament> trouverAvantExpiration (Date date);

    List<Medicament> trouverExpires ();

    List<Medicament> rechercheParFournisseur(Integer idFournisseur);}

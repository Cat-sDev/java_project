package application.dao.impl;

import application.model.Pharmacien;

import java.util.List;

public interface PharmacienDAO {

    void ajouter(Pharmacien pharmacien);

    void modifier(Pharmacien pharmacien);

    void supprimer(Integer idUtilisateur);

    void modifierSuspension(Integer idUtilisateur, boolean suspendu);

    Pharmacien trouverParId(Integer idUtilisateur);

    List<Pharmacien> trouverTous();

    List<Pharmacien> rechercherParNom(String motCle);
}
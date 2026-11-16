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

    /**
     * Produits dont la date d'expiration tombe avant la date limite ET qui ne
     * sont pas déjà expirés. Sert aux alertes : sans cette borne basse, un
     * produit périmé serait compté deux fois (une fois comme périmé, une fois
     * comme proche de l'expiration).
     */
    List<Medicament> trouverAvantExpirationNonExpiree (Date dateLimite);

    List<Medicament> trouverExpires ();

    /**
     * Nombre de médicaments au catalogue. Un COUNT évite de charger tout le
     * catalogue (et ses jointures) en mémoire pour un simple affichage.
     */
    int compterMedicaments ();

    List<Medicament> rechercheParFournisseur(Integer idFournisseur);

    /**
     * Médicaments les plus vendus sur les 90 derniers jours, complets avec
     * catégorie et fournisseur. Sert à l'ajout rapide de l'écran de vente.
     */
    List<Medicament> trouverPlusVendus(int limite);
}

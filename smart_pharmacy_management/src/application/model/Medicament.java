package application.model;

import application.controller.FournisseurController;

import java.util.Locale;

public class Medicament {
    private int idMedicament;
    private String nomMedicament;
    private String categorieMedicament;
    private String descriptionMedicament;
    private double prixDAchatMedicament;
    private double prixDeVenteMedicament;
    private double quantiteStockMedicament;
    private double seuilMinimalMedicament;
    private double dateDExpirationMedicament;
    private double dateDeFabricationMedicament;
    private String typeVente;
    private Fournisseur fournisseurMedicament;
    private Categorie CategorieMedicament;

    // Constructeur sans paramètres
    public Medicament() {
    }

    // Constructeur partiel (nom, catégorie, prix de vente, quantité en stock)
    public Medicament(String nomMedicament, String categorieMedicament,
            double prixDeVenteMedicament, double quantiteStockMedicament) {
        this.nomMedicament = nomMedicament;
        this.categorieMedicament = categorieMedicament;
        this.prixDeVenteMedicament = prixDeVenteMedicament;
        this.quantiteStockMedicament = quantiteStockMedicament;
    }

    // Constructeur complet
    public Medicament(int idMedicament, String nomMedicament, String categorieMedicament,
            String descriptionMedicament, double prixDAchatMedicament,
            double prixDeVenteMedicament, double quantiteStockMedicament,
            double seuilMinimalMedicament, double dateDExpirationMedicament,
            double dateDeFabricationMedicament, Fournisseur fournisseurMedicament, String typeVente) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.categorieMedicament = categorieMedicament;
        this.descriptionMedicament = descriptionMedicament;
        this.prixDAchatMedicament = prixDAchatMedicament;
        this.prixDeVenteMedicament = prixDeVenteMedicament;
        this.quantiteStockMedicament = quantiteStockMedicament;
        this.seuilMinimalMedicament = seuilMinimalMedicament;
        this.dateDExpirationMedicament = dateDExpirationMedicament;
        this.dateDeFabricationMedicament = dateDeFabricationMedicament;
        this.fournisseurMedicament = fournisseurMedicament;
        this.typeVente = typeVente;
    }

    // Getters et Setters
    public int getIdMedicament() {
        return idMedicament;
    }
    public void setIdMedicament(int idMedicament) {
        this.idMedicament = idMedicament;
    }

    public String getNomMedicament() {
        return nomMedicament;
    }
    public void setNomMedicament(String nomMedicament) {
        this.nomMedicament = nomMedicament;
    }

    public String getCategorieMedicament() {
        return categorieMedicament;
    }
    public void setCategorieMedicament(String categorieMedicament) {
        this.categorieMedicament = categorieMedicament;
    }

    public String getDescriptionMedicament() {
        return descriptionMedicament;
    }
    public void setDescriptionMedicament(String descriptionMedicament) {
        this.descriptionMedicament = descriptionMedicament;
    }

    public double getPrixDAchatMedicament() {
        return prixDAchatMedicament;
    }
    public void setPrixDAchatMedicament(double prixDAchatMedicament) {
        this.prixDAchatMedicament = prixDAchatMedicament;
    }

    public double getPrixDeVenteMedicament() {
        return prixDeVenteMedicament;
    }
    public void setPrixDeVenteMedicament(double prixDeVenteMedicament) {
        this.prixDeVenteMedicament = prixDeVenteMedicament;
    }

    public double getQuantiteStockMedicament() {
        return quantiteStockMedicament;
    }
    public void setQuantiteStockMedicament(double quantiteStockMedicament) {
        this.quantiteStockMedicament = quantiteStockMedicament;
    }

    public double getSeuilMinimalMedicament() {
        return seuilMinimalMedicament;
    }
    public void setSeuilMinimalMedicament(double seuilMinimalMedicament) {
        this.seuilMinimalMedicament = seuilMinimalMedicament;
    }

    public double getDateDExpirationMedicament() {
        return dateDExpirationMedicament;
    }
    public void setDateDExpirationMedicament(double dateDExpirationMedicament) {
        this.dateDExpirationMedicament = dateDExpirationMedicament;
    }

    public double getDateDeFabricationMedicament() {
        return dateDeFabricationMedicament;
    }
    public void setDateDeFabricationMedicament(double dateDeFabricationMedicament) {
        this.dateDeFabricationMedicament = dateDeFabricationMedicament;
    }


    public String getIndication() {
        return typeVente;
    }
    public void setIndication(String typeVente) {
        this.typeVente = typeVente;
    }
}

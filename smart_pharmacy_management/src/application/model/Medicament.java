package application.model;


import java.util.Locale;

public class Medicament {
    private String idMedicament;
    private String nomMedicament;
    private String descriptionMedicament;
    private double prixDAchatMedicament;
    private double prixDeVenteMedicament;
    private double quantiteStockMedicament;
    private double seuilMinimalMedicament;
    private String dateDExpirationMedicament;
    private String dateDeFabricationMedicament;
    private String typeVente;
    private Fournisseur fournisseurMedicament;
    private Categorie categorieMedicament;

    // Constructeur sans paramètres
    public Medicament() {
    }

    // Constructeur partiel (nom, catégorie, prix de vente, quantité en stock)
    public Medicament(String nomMedicament,
            double prixDeVenteMedicament, double quantiteStockMedicament) {
        this.nomMedicament = nomMedicament;
        this.prixDeVenteMedicament = prixDeVenteMedicament;
        this.quantiteStockMedicament = quantiteStockMedicament;
    }

    // Constructeur complet
    public Medicament(String idMedicament, String nomMedicament,Categorie categorieMedicament,
            String descriptionMedicament, double prixDAchatMedicament,
            double prixDeVenteMedicament, double quantiteStockMedicament,
            double seuilMinimalMedicament, String dateDExpirationMedicament,
            String dateDeFabricationMedicament, Fournisseur fournisseurMedicament, String typeVente) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.descriptionMedicament = descriptionMedicament;
        this.prixDAchatMedicament = prixDAchatMedicament;
        this.prixDeVenteMedicament = prixDeVenteMedicament;
        this.quantiteStockMedicament = quantiteStockMedicament;
        this.seuilMinimalMedicament = seuilMinimalMedicament;
        this.dateDExpirationMedicament = dateDExpirationMedicament;
        this.dateDeFabricationMedicament = dateDeFabricationMedicament;
        this.fournisseurMedicament = fournisseurMedicament;
        this.categorieMedicament = categorieMedicament;
        this.typeVente = typeVente;
    }

    // Getters et Setters
    public String getIdMedicament() {
        return idMedicament;
    }
    public void setIdMedicament(String idMedicament) {
        this.idMedicament = idMedicament;
    }

    public String getNomMedicament() {
        return nomMedicament;
    }
    public void setNomMedicament(String nomMedicament) {
        this.nomMedicament = nomMedicament;
    }

    public Categorie getCategorieMedicament() {
        return categorieMedicament;
    }
    public void setCategorieMedicament(Categorie categorieMedicament) {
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

    public String getDateDExpirationMedicament() {
        return dateDExpirationMedicament;
    }
    public void setDateDExpirationMedicament(String dateDExpirationMedicament) {
        this.dateDExpirationMedicament = dateDExpirationMedicament;
    }

    public String getDateDeFabricationMedicament() {
        return dateDeFabricationMedicament;
    }
    public void setDateDeFabricationMedicament(String dateDeFabricationMedicament) {
        this.dateDeFabricationMedicament = dateDeFabricationMedicament;
    }


    public String getTypeVente() {
        return typeVente;
    }
    public void setTypeVente(String typeVente) {
        this.typeVente = typeVente;
    }
}

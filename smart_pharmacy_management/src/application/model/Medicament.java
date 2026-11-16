package application.model;

import java.sql.Date;

public class Medicament {
    private Integer idMedicament;
    private String nomMedicament;
    private String descriptionMedicament;
    private double prixDAchatMedicament;
    private double prixDeVenteMedicament;
    private int seuilMinimalMedicament;
    private Date dateDExpirationMedicament;
    private Date dateDeFabricationMedicament;
    private String typeVente;
    private String image;
    private Fournisseur fournisseurMedicament;
    private Categorie categorieMedicament;

    public Medicament() {
    }

    public Medicament(String nomMedicament,
            double prixDeVenteMedicament) {
        this.nomMedicament = nomMedicament;
        this.prixDeVenteMedicament = prixDeVenteMedicament;
    }

    public Medicament(Integer idMedicament, String nomMedicament, Categorie categorieMedicament,
            String descriptionMedicament, double prixDAchatMedicament,
            double prixDeVenteMedicament, int seuilMinimalMedicament, Date dateDExpirationMedicament,
            Date dateDeFabricationMedicament, Fournisseur fournisseurMedicament, String typeVente) {
        this(idMedicament, nomMedicament, categorieMedicament, descriptionMedicament,
                prixDAchatMedicament, prixDeVenteMedicament, seuilMinimalMedicament,
                dateDExpirationMedicament, dateDeFabricationMedicament,
                fournisseurMedicament, typeVente, null);
    }

    public Medicament(Integer idMedicament, String nomMedicament, Categorie categorieMedicament,
            String descriptionMedicament, double prixDAchatMedicament,
            double prixDeVenteMedicament, int seuilMinimalMedicament, Date dateDExpirationMedicament,
            Date dateDeFabricationMedicament, Fournisseur fournisseurMedicament, String typeVente,
            String image) {
        this.idMedicament = idMedicament;
        this.nomMedicament = nomMedicament;
        this.descriptionMedicament = descriptionMedicament;
        this.prixDAchatMedicament = prixDAchatMedicament;
        this.prixDeVenteMedicament = prixDeVenteMedicament;
        this.seuilMinimalMedicament = seuilMinimalMedicament;
        this.dateDExpirationMedicament = dateDExpirationMedicament;
        this.dateDeFabricationMedicament = dateDeFabricationMedicament;
        this.fournisseurMedicament = fournisseurMedicament;
        this.categorieMedicament = categorieMedicament;
        this.typeVente = typeVente;
        this.image = image;
    }

    public Integer getIdMedicament() {
        return idMedicament;
    }
    public void setIdMedicament(Integer idMedicament) {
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

    public int getSeuilMinimalMedicament() {
        return seuilMinimalMedicament;
    }
    public void setSeuilMinimalMedicament(int seuilMinimalMedicament) {
        this.seuilMinimalMedicament = seuilMinimalMedicament;
    }

    public Date getDateDExpirationMedicament() {
        return dateDExpirationMedicament;
    }
    public void setDateDExpirationMedicament(Date dateDExpirationMedicament) {
        this.dateDExpirationMedicament = dateDExpirationMedicament;
    }

    public Date getDateDeFabricationMedicament() {
        return dateDeFabricationMedicament;
    }
    public void setDateDeFabricationMedicament(Date dateDeFabricationMedicament) {
        this.dateDeFabricationMedicament = dateDeFabricationMedicament;
    }

    public String getTypeVente() {
        return typeVente;
    }
    public void setTypeVente(String typeVente) {
        this.typeVente = typeVente;
    }

    public String getImage() {
        return image;
    }
    public void setImage(String image) {
        this.image = image;
    }

    public Fournisseur getFournisseurMedicament() {
        return fournisseurMedicament;
    }
    public void setFournisseurMedicament(Fournisseur fournisseurMedicament) {
        this.fournisseurMedicament = fournisseurMedicament;
    }
}

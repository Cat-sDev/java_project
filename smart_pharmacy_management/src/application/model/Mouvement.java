package application.model;

import java.util.Date;

import java.util.Date;

public class Mouvement {
    private Integer idMouvement;
    private Stock stock;
    private String typeMouvement;
    private int quantiteMouvement;
    private Date dateMouvement;

    public Mouvement() {}

    public Mouvement(Integer idMouvement, Stock stock, String typeMouvement, int quantiteMouvement, Date dateMouvement) {
        this.idMouvement = idMouvement;
        this.stock = stock;
        this.typeMouvement = typeMouvement;
        this.quantiteMouvement = quantiteMouvement;
        this.dateMouvement = dateMouvement;
    }

    public Integer getIdMouvement() {
        return idMouvement;
    }
    public void setIdMouvement(Integer idMouvement) {
        this.idMouvement = idMouvement;
    }

    public Stock getStock() {
        return stock;
    }
    public void setStock(Stock stock) {
        this.stock = stock;
    }

    public String getTypeMouvement() {
        return typeMouvement;
    }
    public void setTypeMouvement(String typeMouvement) {
        this.typeMouvement = typeMouvement;
    }

    public int getQuantiteMouvement() {
        return quantiteMouvement;
    }
    public void setQuantiteMouvement(int quantiteMouvement) {
        this.quantiteMouvement = quantiteMouvement;
    }

    public Date getDateMouvement() {
        return dateMouvement;
    }
    public void setDateMouvement(Date dateMouvement) {
        this.dateMouvement = dateMouvement;
    }
}

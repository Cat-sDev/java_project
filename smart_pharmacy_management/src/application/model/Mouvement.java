package application.model;

import application.controller.StockController;


public class Mouvement {
    private int idMouvement;
    private Stock stock;
    private String typeMouvement;
    private int quantiteMouvement;
    private String dateMouvement;

    public Mouvement() {}

    public Mouvement(int idMouvement, Stock stock, String typeMouvement, int quantiteMouvement, String dateMouvement) {
        this.idMouvement = idMouvement;
        this.stock = stock;
        this.typeMouvement = typeMouvement;
        this.quantiteMouvement = quantiteMouvement;
        this.dateMouvement = dateMouvement;
    }

    public int getIdMouvement() {
        return idMouvement;
    }
    public void setIdMouvement(int idMouvement) {
        this.idMouvement = idMouvement;
    }

    public  Stock getStock() {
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

    public String getDateMouvement() {
        return dateMouvement;
    }
    public void setDateMouvement(String dateMouvement) {
        this.dateMouvement = dateMouvement;
    }
}

package application.model;


public class Mouvement {
    private String idMouvement;
    private Stock stock;
    private String typeMouvement;
    private int quantiteMouvement;
    private String dateMouvement;

    public Mouvement() {}

    public Mouvement(String idMouvement, Stock stock, String typeMouvement, int quantiteMouvement, String dateMouvement) {
        this.idMouvement = idMouvement;
        this.stock = stock;
        this.typeMouvement = typeMouvement;
        this.quantiteMouvement = quantiteMouvement;
        this.dateMouvement = dateMouvement;
    }

    public String getIdMouvement() {
        return idMouvement;
    }
    public void setIdMouvement(String idMouvement) {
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

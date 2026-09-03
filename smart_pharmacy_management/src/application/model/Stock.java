package application.model;

public class Stock {
    private String idStock;
    private Medicament medicament;
    private int quantiteStockDisponible;

    public Stock(){}

    public Stock(String idStock, Medicament medicament, int quantiteStockDisponible) {
        this.idStock = idStock;
        this.medicament = medicament;
        this.quantiteStockDisponible = quantiteStockDisponible;
    }

    public String getIdStock() {
        return idStock;
    }
    public void setIdStock(String idStock) {
        this.idStock = idStock;
    }

    public Medicament getMedicament() {
        return medicament;
    }
    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public int getQuantiteStockDisponible() {
        return quantiteStockDisponible;
    }
    public void setQuantiteStockDisponible(int quantiteStockDisponible) {
        this.quantiteStockDisponible = quantiteStockDisponible;
    }


}



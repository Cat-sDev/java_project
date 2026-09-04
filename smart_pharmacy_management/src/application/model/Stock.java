package application.model;

public class Stock {
    private int idStock;
    private Medicament medicament;
    private int quantiteStockDisponible;

    public Stock(){}

    public Stock(int idStock, Medicament medicament, int quantiteStockDisponible) {
        this.idStock = idStock;
        this.medicament = medicament;
        this.quantiteStockDisponible = quantiteStockDisponible;
    }

    public int getIdStock() {
        return idStock;
    }
    public void setIdStock(int idStock) {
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



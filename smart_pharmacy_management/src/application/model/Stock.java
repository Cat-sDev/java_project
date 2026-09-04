package application.model;

public class Stock {
    private Integer idStock;
    private Medicament medicament;
    private int quantiteStockDisponible;

    public Stock(){}

    public Stock(Integer idStock, Medicament medicament, int quantiteStockDisponible) {
        this.idStock = idStock;
        this.medicament = medicament;
        this.quantiteStockDisponible = quantiteStockDisponible;
    }

    public Integer getIdStock() {
        return idStock;
    }
    public void setIdStock(Integer idStock) {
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

package application.model;

public class Reservation {
    private Integer idReservation;
    private Medicament medicament;
    private Client client;
    private String dateReservation;
    private int quantiteReservation;
    private String statutReservation;

    public Reservation() {}

    public Reservation(Integer idReservation, Medicament medicament, Client client, String dateReservation, int quantiteReservation, String statutReservation) {
        this.idReservation = idReservation;
        this.medicament = medicament;
        this.client = client;
        this.dateReservation = dateReservation;
        this.quantiteReservation = quantiteReservation;
        this.statutReservation = statutReservation;
    }

    public Integer getIdReservation() {
        return idReservation;
    }
    public void setIdReservation(Integer idReservation) {
        this.idReservation = idReservation;
    }

    public Medicament getMedicament() {
        return medicament;
    }
    public void setMedicament(Medicament medicament) {
        this.medicament = medicament;
    }

    public Client getClient() {
        return client;
    }
    public void setClient(Client client) {
        this.client = client;
    }

    public String getDateReservation() {
        return dateReservation;
    }
    public void setDateReservation(String dateReservation) {
        this.dateReservation = dateReservation;
    }

    public int getQuantiteReservation() {
        return quantiteReservation;
    }
    public void setQuantiteReservation(int quantiteReservation) {
        this.quantiteReservation = quantiteReservation;
    }

    public String getStatutReservation() {
        return statutReservation;
    }
    public void setStatutReservation(String statutReservation) {
        this.statutReservation = statutReservation;
    }

}

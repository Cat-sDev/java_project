package application.model;

import java.sql.Timestamp;

public class Ordonnance {

    public static final String STATUT_EN_ATTENTE = "En attente";
    public static final String STATUT_VALIDEE = "Validée";
    public static final String STATUT_REFUSEE = "Refusée";

    private Integer idOrdonnance;
    private Integer idClient;
    private Client client;
    private String nomOriginal;
    private String typeMime;
    private long taille;
    private byte[] contenu;
    private Timestamp dateUpload;
    private String statut;
    private Integer idPharmacien;
    private Timestamp dateControle;

    public Ordonnance() {}

    public Ordonnance(Integer idClient, String nomOriginal, String typeMime,
                      long taille, byte[] contenu) {
        this.idClient = idClient;
        this.nomOriginal = nomOriginal;
        this.typeMime = typeMime;
        this.taille = taille;
        this.contenu = contenu;
        this.statut = STATUT_EN_ATTENTE;
    }

    public Integer getIdOrdonnance() { return idOrdonnance; }
    public void setIdOrdonnance(Integer idOrdonnance) { this.idOrdonnance = idOrdonnance; }
    public Integer getIdClient() { return idClient; }
    public void setIdClient(Integer idClient) { this.idClient = idClient; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public String getNumero() {
        return idOrdonnance == null ? "-" : "ORD-" + String.format("%04d", idOrdonnance);
    }
    public String getNomOriginal() { return nomOriginal; }
    public void setNomOriginal(String nomOriginal) { this.nomOriginal = nomOriginal; }
    public String getTypeMime() { return typeMime; }
    public void setTypeMime(String typeMime) { this.typeMime = typeMime; }
    public long getTaille() { return taille; }
    public void setTaille(long taille) { this.taille = taille; }
    public byte[] getContenu() { return contenu; }
    public void setContenu(byte[] contenu) { this.contenu = contenu; }
    public Timestamp getDateUpload() { return dateUpload; }
    public void setDateUpload(Timestamp dateUpload) { this.dateUpload = dateUpload; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public Integer getIdPharmacien() { return idPharmacien; }
    public void setIdPharmacien(Integer idPharmacien) { this.idPharmacien = idPharmacien; }
    public Timestamp getDateControle() { return dateControle; }
    public void setDateControle(Timestamp dateControle) { this.dateControle = dateControle; }
}

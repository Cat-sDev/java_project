package application.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Vente {

    private Integer idVente;
    private Integer idClient;
    private Integer idUtilisateur;
    private Timestamp dateVente;
    private double montantTotal;
    private List<DetailVente> lignes = new ArrayList<>();

    public Vente() {
    }

    public Vente(Integer idVente, Integer idClient, Integer idUtilisateur, Timestamp dateVente, double montantTotal) {
        this.idVente = idVente;
        this.idClient = idClient;
        this.idUtilisateur = idUtilisateur;
        this.dateVente = dateVente;
        this.montantTotal = montantTotal;
    }

    public Integer getIdVente() { return idVente; }
    public void setIdVente(Integer idVente) { this.idVente = idVente; }
    public Integer getIdClient() { return idClient; }
    public void setIdClient(Integer idClient) { this.idClient = idClient; }
    public Integer getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Integer idUtilisateur) { this.idUtilisateur = idUtilisateur; }
    public Timestamp getDateVente() { return dateVente; }
    public void setDateVente(Timestamp dateVente) { this.dateVente = dateVente; }
    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }
    public List<DetailVente> getLignes() { return lignes; }
    public void setLignes(List<DetailVente> lignes) { this.lignes = lignes; }
    public void ajouterLigne(DetailVente ligne) { this.lignes.add(ligne); }

    public double calculerMontantTotal() {
        double total = 0;
        for (DetailVente ligne : lignes) {
            total += ligne.getMontant();
        }
        this.montantTotal = total;
        return total;
    }

    @Override
    public String toString() {
        return "Vente{idVente=" + idVente + ", idClient=" + idClient + ", montantTotal=" + montantTotal + "}";
    }
}
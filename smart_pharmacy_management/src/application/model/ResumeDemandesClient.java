package application.model;

import java.sql.Timestamp;
import java.util.Objects;

// Une ligne de la file : un client et le nombre de ses demandes à traiter.
public class ResumeDemandesClient {
    private final Client client;
    private final int enAttente;
    private final int confirmees;
    private final Timestamp plusAncienne;

    public ResumeDemandesClient(Client client, int enAttente, int confirmees, Timestamp plusAncienne) {
        this.client = client;
        this.enAttente = enAttente;
        this.confirmees = confirmees;
        this.plusAncienne = plusAncienne;
    }

    public Client getClient() { return client; }
    public int getEnAttente() { return enAttente; }
    public int getConfirmees() { return confirmees; }
    public Timestamp getPlusAncienne() { return plusAncienne; }

    // Sert à détecter qu'un rafraîchissement n'a rien changé (voir SuiviDemandes).
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResumeDemandesClient autre)) return false;
        return enAttente == autre.enAttente
                && confirmees == autre.confirmees
                && Objects.equals(client.getIdClient(), autre.client.getIdClient())
                && Objects.equals(plusAncienne, autre.plusAncienne);
    }

    @Override
    public int hashCode() {
        return Objects.hash(client.getIdClient(), enAttente, confirmees, plusAncienne);
    }
}
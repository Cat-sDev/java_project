package application.model;

public class Client extends Utilisateur {

    private Integer idClient;   // clé propre à CLIENT (IDCL) — Integer, cohérent avec le pattern
    private String adresse;
    private boolean suspendu;

    public Client() {}

    public Client(Integer idUser, Integer idClient, String prenom, String nom,
                  String email, String telephone, String motDePasse, String adresse) {
        super(idUser, prenom, nom, motDePasse, email, telephone);
        this.idClient = idClient;
        this.adresse = adresse;
    }

    @Override
    public String getRole() {
        return "Client";
    }

    public Integer getIdClient() { return idClient; }
    public void setIdClient(Integer idClient) { this.idClient = idClient; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public boolean isSuspendu() { return suspendu; }
    public void setSuspendu(boolean suspendu) { this.suspendu = suspendu; }

    public String getNomComplet() {
        return (getPrenom() == null ? "" : getPrenom()) + " " + (getNom() == null ? "" : getNom());
    }

    @Override
    public String toString() {
        return "Client{idClient=" + idClient + ", nom='" + getNomComplet() + "'}";
    }
}
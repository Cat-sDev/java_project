package application.model;

public class Client {

    private int idUtil;      // clé partagée avec UTILISATEUR
    private int idClient;    // clé propre à CLIENT (IDCL)
    private String prenom;
    private String nom;
    private String email;
    private String telephone;
    private String motDePasse;
    private String adresse;

    public Client() {
    }

    public Client(int idUtil, int idClient, String prenom, String nom,
                  String email, String telephone, String motDePasse, String adresse) {
        this.idUtil = idUtil;
        this.idClient = idClient;
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
        this.adresse = adresse;
    }

    public int getIdUtil() { return idUtil; }
    public void setIdUtil(int idUtil) { this.idUtil = idUtil; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getNomComplet() {
        return (prenom == null ? "" : prenom) + " " + (nom == null ? "" : nom);
    }

    @Override
    public String toString() {
        return "Client{idClient=" + idClient + ", nom='" + getNomComplet() + "', telephone='" + telephone + "'}";
    }
}
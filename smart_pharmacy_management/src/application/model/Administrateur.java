package application.model;

public class Administrateur extends Utilisateur {

    public Administrateur() {}

    @Override
    public String getRole(){
        return "Administrateur";
    }
}
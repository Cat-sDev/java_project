package impl;

import java.util.List;


public class Utilisateur {


public interface UtilisateurDAO {

    Utilisateur authentifier(String email, String motDePasseHache) throws Exception;
    void creerUtilisateur(Utilisateur utilisateur, String numeroOrdreSiPharmacien) throws Exception;
    void modifier(Utilisateur utilisateur) throws Exception;
    void supprimer(int idUtil) throws Exception;
    Utilisateur rechercherParId(int idUtil) throws Exception;
    List<Utilisateur> listerTous() throws Exception;
}

public int getIdUtil() {
	// TODO Auto-generated method stub
	return 0;
}
}
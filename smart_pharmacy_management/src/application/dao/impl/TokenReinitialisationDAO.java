package application.dao.impl;

import application.model.TokenReinitialisation;

public interface TokenReinitialisationDAO {

    void creer(Integer idUtil, String tokenHache, java.time.LocalDateTime dateExpiration);

    TokenReinitialisation trouverParTokenHache(String tokenHache);

    void marquerUtilise(Integer idToken);

    void supprimerExpires();

    int getDureeValiditeMinutes();
}

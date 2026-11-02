package application.model;

import java.time.LocalDateTime;

public class TokenReinitialisation {

    private Integer idToken;
    private Integer idUtil;
    private String tokenHache;
    private LocalDateTime dateExpiration;
    private boolean utilise;

    public TokenReinitialisation() {}

    public TokenReinitialisation(Integer idToken, Integer idUtil, String tokenHache,
                                 LocalDateTime dateExpiration, boolean utilise) {
        this.idToken = idToken;
        this.idUtil = idUtil;
        this.tokenHache = tokenHache;
        this.dateExpiration = dateExpiration;
        this.utilise = utilise;
    }

    public Integer getIdToken() { return idToken; }
    public void setIdToken(Integer idToken) { this.idToken = idToken; }

    public Integer getIdUtil() { return idUtil; }
    public void setIdUtil(Integer idUtil) { this.idUtil = idUtil; }

    public String getTokenHache() { return tokenHache; }
    public void setTokenHache(String tokenHache) { this.tokenHache = tokenHache; }

    public LocalDateTime getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDateTime dateExpiration) { this.dateExpiration = dateExpiration; }

    public boolean isUtilise() { return utilise; }
    public void setUtilise(boolean utilise) { this.utilise = utilise; }

    public boolean estExpiré() {
        return dateExpiration == null || LocalDateTime.now().isAfter(dateExpiration);
    }

    public boolean estValide() {
        return !utilise && !estExpiré();
    }
}

package application.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class TokenUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final int TAILLE_TOKEN_OCTETS = 32;

    private TokenUtil() {}

    /**
     * Génère un token aléatoire cryptographiquement fort, encodé en Base64 URL-safe.
     * Exemple : "aBcDeFgHiJkLmNoPqRsTuVwXyZ0123456789"
     */
    public static String genererToken() {
        byte[] octets = new byte[TAILLE_TOKEN_OCTETS];
        RANDOM.nextBytes(octets);
        return ENCODER.encodeToString(octets);
    }

    /**
     * Hachage déterministe (sans sel aléatoire) : le même token produit toujours
     * le même hash, ce qui permet de le retrouver en base par requête SQL exacte.
     * Le token a déjà 32 octets d'entropie, un SHA-256 simple suffit.
     * Le token en clair ne doit JAMAIS être écrit en base ni dans les logs.
     */
    public static String hacher(String tokenClair) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(tokenClair.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 indisponible", e);
        }
    }
}

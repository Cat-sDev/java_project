package application.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordUtil {

    private static final int TAILLE_SEL = 16; // octets
    private static final String ALGORITHME = "SHA-256";

    private PasswordUtil() {}

    // À utiliser avant tout INSERT/UPDATE de MOTDEPASS.
    public static String hacher(String motDePasseClair) {
        try {
            byte[] sel = genererSel();
            byte[] hash = hacherAvecSel(motDePasseClair, sel);
            // Stocké sous la forme "sel_en_base64:hash_en_base64" dans la colonne
            // MOTDEPASS (longtext, donc aucune limite de taille à gérer).
            return Base64.getEncoder().encodeToString(sel) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algorithme indisponible : " + ALGORITHME, e);
        }
    }

    // À utiliser au moment du login, pour comparer le mot de passe saisi
    // avec la valeur stockée en base.
    public static boolean verifier(String motDePasseClair, String motDePasseHacheStocke) {
        try {
            String[] parties = motDePasseHacheStocke.split(":");
            if (parties.length != 2) return false;

            byte[] sel = Base64.getDecoder().decode(parties[0]);
            byte[] hashAttendu = Base64.getDecoder().decode(parties[1]);
            byte[] hashCalcule = hacherAvecSel(motDePasseClair, sel);

            // MessageDigest.isEqual (et non Arrays.equals) : comparaison en temps constant,
            // pour éviter une attaque par mesure de timing sur la comparaison de hash.
            return MessageDigest.isEqual(hashAttendu, hashCalcule);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Algorithme indisponible : " + ALGORITHME, e);
        }
    }

    private static byte[] genererSel() {
        byte[] sel = new byte[TAILLE_SEL];
        new SecureRandom().nextBytes(sel);
        return sel;
    }

    private static byte[] hacherAvecSel(String motDePasse, byte[] sel) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance(ALGORITHME);
        digest.update(sel);
        return digest.digest(motDePasse.getBytes());
    }
}
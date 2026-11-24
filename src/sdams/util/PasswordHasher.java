package sdams.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Turns a password into a SHA-256 hash, so no plain passwords are saved.
 *
 * @author Player H
 */
public final class PasswordHasher { // EXTRA: password hashing

    private static final String ALGORITHM = "SHA-256";

    private PasswordHasher() {
    }

    /** Returns the SHA-256 hash of the text as 64 hex characters. */
    public static String hash(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] bytes = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // Every Java install must support SHA-256, so this means a broken JDK
            throw new IllegalStateException("SHA-256 is not available.", e);
        }
    }
}

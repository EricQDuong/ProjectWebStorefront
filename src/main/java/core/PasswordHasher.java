/**
 * Project: ProjectWebStorefront
 * Purpose Details: Hashes and checks admin passwords with PBKDF2 (HMAC-SHA256, random salt), so the
 *                  admin_user table never stores a plain-text password. Running main() prints a new
 *                  salt and hash, which is how the starter admin account in V3__Create_Admin_User.sql
 *                  was generated.
 * Course: CMPSC 221
 * Author: Eric Duong
 * Date Developed: 12/10/2026
 * Last Date Changed: 12/10/2026
 * Revision: 1.0
 */
package core;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;

public final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private PasswordHasher() {
        // Utility class: only static methods.
    }

    /** Creates a new random salt, written as 32 hex characters. */
    public static String newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return HEX.formatHex(salt);
    }

    /** Returns the PBKDF2 hash of the password with the given salt, written as 64 hex characters. */
    public static String hash(String password, String saltHex) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), HEX.parseHex(saltHex), ITERATIONS, KEY_LENGTH_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            return HEX.formatHex(hash);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("PBKDF2 is not available in this Java runtime", ex);
        } finally {
            spec.clearPassword();
        }
    }

    /** True when the password produces the stored hash. Uses a constant-time comparison. */
    public static boolean matches(String password, String saltHex, String expectedHashHex) {
        if (password == null || password.isEmpty() || saltHex == null || expectedHashHex == null) {
            return false;
        }
        byte[] actual = hash(password, saltHex).getBytes(StandardCharsets.US_ASCII);
        byte[] expected = expectedHashHex.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(actual, expected);
    }

    /**
     * Prints a salt and hash for a new admin password, for example:
     * java -cp target/classes core.PasswordHasher MyNewPassword
     * Then add them with INSERT INTO admin_user (username, password_salt, password_hash) VALUES (...).
     */
    public static void main(String[] args) {
        if (args.length != 1 || args[0].isEmpty()) {
            System.out.println("Usage: java core.PasswordHasher <password>");
            return;
        }
        String salt = newSalt();
        System.out.println("password_salt = " + salt);
        System.out.println("password_hash = " + hash(args[0], salt));
    }
}

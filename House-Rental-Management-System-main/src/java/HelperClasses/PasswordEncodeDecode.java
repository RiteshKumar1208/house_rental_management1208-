/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package HelperClasses;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing utilities.
 *
 * The old implementation used Base64, which is NOT encryption: anyone
 * with database access can decode every password instantly. Passwords
 * are now hashed with PBKDF2-HMAC-SHA256 and a random salt.
 *
 * For backward compatibility, verifying a password against a legacy
 * Base64-encoded value is still supported until those accounts are
 * re-registered / re-hashed.
 */
public class PasswordEncodeDecode {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 16384;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    //this method encode(hash) the password
    public static String getEncodedString(String password) {
        try {
            byte[] salt = new byte[SALT_BYTES];
            RANDOM.nextBytes(salt);
            byte[] hash = pbkdf2(password.toCharArray(), salt);
            return "pbkdf2$" + ITERATIONS
                    + "$" + Base64.getEncoder().encodeToString(salt)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    /**
     * Verifies a raw password against a stored value. Handles the new
     * PBKDF2 format as well as legacy Base64-encoded passwords.
     */
    public static boolean isPasswordMatch(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith("pbkdf2$")) {
            try {
                String[] parts = storedPassword.split("\\$");
                int iterations = Integer.parseInt(parts[1]);
                byte[] salt = Base64.getDecoder().decode(parts[2]);
                byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
                byte[] actualHash = pbkdf2(rawPassword.toCharArray(), salt, iterations);
                return MessageDigest.isEqual(expectedHash, actualHash);
            } catch (Exception e) {
                return false;
            }
        }
        // legacy Base64 value: decode and compare in constant time
        try {
            byte[] legacy = Base64.getMimeDecoder().decode(storedPassword);
            byte[] actual = rawPassword.getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(legacy, actual);
        } catch (Exception e) {
            return false;
        }
    }

    //this method decode the password (legacy Base64 support only).
    //It must not be used to display passwords anywhere in the UI.
    @Deprecated
    public static String getDecodeString(String encryptedPassword) {
        try {
            return new String(Base64.getMimeDecoder().decode(encryptedPassword));
        } catch (Exception e) {
            return "";
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) {
        return pbkdf2(password, salt, ITERATIONS);
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }
}

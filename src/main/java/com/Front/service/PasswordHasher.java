package com.Front.service;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility for hashing and verifying user passwords using PBKDF2 with HMAC-SHA256
 * and a per-password random salt[cite: 26].
 *
 * <p>Stored values use the {@code base64(salt):base64(derivedKey)} format so each
 * password produces a distinct hash even when identical[cite: 26].
 */
public final class PasswordHasher {
    private static final int ITERATIONS = 120_000; // raise over time as hardware improves
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {}

    /**
     * Generates a fresh random salt and derives a salted password hash string in
     * {@code salt:hash} format[cite: 26].
     *
     * @param password plain-text password to hash
     * @return encoded {@code salt:hash} string
     * @throws ServiceExceptions.PasswordHashingException if the PBKDF2 algorithm
     *         is unavailable in the runtime environment
     */
    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        return encode(salt) + ":" + encode(derive(password, salt));
    }

    /**
     * Verifies {@code password} against a stored {@code salt:hash} string using a
     * constant-time comparison[cite: 26].
     *
     * @param password candidate plain-text password
     * @param stored previously generated {@code salt:hash} value
     * @return {@code true} if the derived key matches the stored hash
     * @throws ServiceExceptions.PasswordHashingException if key derivation fails[cite: 26, 27]
     */
    public static boolean verify(String password, String stored) {
        String[] parts = stored.split(":");
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        byte[] actual = derive(password, Base64.getDecoder().decode(parts[0]));
        return MessageDigest.isEqual(expected, actual); // constant-time, unlike equals()
    }

    private static byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                                   .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new ServiceExceptions.PasswordHashingException(e);
        }
    }

    private static String encode(byte[] bytes) { return Base64.getEncoder().encodeToString(bytes); }
}
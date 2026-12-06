package pl.gastromanager.auth.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtils {

    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;

    private static final SecureRandom RANDOM =
            new SecureRandom();

    // TWORZENIE HASHU HASLA
    public static String hashPassword(String haslo) {

        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);

        byte[] hash = generateHash(
                haslo, salt, ITERATIONS
        );

        return ITERATIONS + ":" +
                Base64.getEncoder().encodeToString(salt)
                + ":" +
                Base64.getEncoder().encodeToString(hash);
    }

    // WERYFIKACJA HASLA
    public static boolean verifyPassword(
            String haslo, String zapisanyHash) {

        try {
            String[] parts = zapisanyHash.split(":");

            if (parts.length != 3) {
                return false;
            }

            int iterations = Integer.parseInt(parts[0]);

            if (iterations < 10000 ||
                iterations > 1000000) {
                return false;
            }

            byte[] salt =
                    Base64.getDecoder().decode(parts[1]);

            byte[] expected =
                    Base64.getDecoder().decode(parts[2]);

            byte[] actual = generateHash(
                    haslo, salt, iterations
            );

            return MessageDigest.isEqual(
                    expected, actual
            );

        } catch (IllegalArgumentException |
                 NullPointerException e) {
            return false;
        }
    }

    // ALGORYTM PBKDF2
    private static byte[] generateHash(
            String haslo,
            byte[] salt,
            int iterations) {

        PBEKeySpec spec = new PBEKeySpec(
                haslo.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory
                    .generateSecret(spec)
                    .getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Błąd przetwarzania hasła", e
            );

        } finally {
            spec.clearPassword();
        }
    }
}

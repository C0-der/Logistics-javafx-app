package tsiupackages.logistics;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

final class PasswordHasher {
    private static final String PREFIX = "pbkdf2-sha256$";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
    }

    static String hash(char[] password) {
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derivedKey = derive(password, salt, ITERATIONS);
        return PREFIX + ITERATIONS + "$"
                + Base64.getEncoder().withoutPadding().encodeToString(salt) + "$"
                + Base64.getEncoder().withoutPadding().encodeToString(derivedKey);
    }

    static boolean verify(char[] password, String storedValue) {
        if (storedValue == null) {
            return false;
        }

        if (!storedValue.startsWith(PREFIX)) {
            byte[] candidate = new String(password).getBytes(StandardCharsets.UTF_8);
            byte[] legacyValue = storedValue.getBytes(StandardCharsets.UTF_8);
            return MessageDigest.isEqual(candidate, legacyValue);
        }

        String[] parts = storedValue.split("\\$", -1);
        if (parts.length != 4 || !"pbkdf2-sha256".equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            if (iterations < 100_000 || iterations > 2_000_000) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedKey = Base64.getDecoder().decode(parts[3]);
            if (salt.length < 16 || expectedKey.length != KEY_BITS / 8) {
                return false;
            }
            byte[] actualKey = derive(password, salt, iterations);
            return MessageDigest.isEqual(actualKey, expectedKey);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    static boolean needsUpgrade(String storedValue) {
        return storedValue != null && !storedValue.startsWith(PREFIX);
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec keySpec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(keySpec)
                    .getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 password hashing is unavailable.", e);
        } finally {
            keySpec.clearPassword();
        }
    }
}

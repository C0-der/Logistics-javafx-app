package tsiupackages.logistics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordHasherTest {
    @Test
    void hashesAndVerifiesPasswords() {
        String hash = PasswordHasher.hash("test-password".toCharArray());

        assertTrue(PasswordHasher.verify("test-password".toCharArray(), hash));
        assertFalse(PasswordHasher.verify("wrong-password".toCharArray(), hash));
    }

    @Test
    void acceptsLegacyPlaintextOnlyForOneTimeUpgrade() {
        String legacyPassword = "local-only-password";

        assertTrue(PasswordHasher.verify(legacyPassword.toCharArray(), legacyPassword));
        assertTrue(PasswordHasher.needsUpgrade(legacyPassword));
        assertFalse(PasswordHasher.needsUpgrade(PasswordHasher.hash(legacyPassword.toCharArray())));
    }
}

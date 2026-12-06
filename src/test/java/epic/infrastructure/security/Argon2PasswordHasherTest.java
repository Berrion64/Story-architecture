package epic.infrastructure.security;

import epic.domain.player.security.PasswordHash;
import epic.domain.player.security.RawPassword;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Argon2PasswordHasherTest {
    @Test
    void hashesWithArgon2idAndRandomSalt() {
        System.out.println("[Argon2PasswordHasherTest] 1. Hashage Argon2id avec sel aleatoire");
        Argon2PasswordHasher hasher = new Argon2PasswordHasher();
        RawPassword raw = new RawPassword("dragon-2026");

        PasswordHash first = hasher.hash(raw);
        PasswordHash second = hasher.hash(raw);

        assertTrue(first.value().startsWith("$argon2id$"), "Hash must start with $argon2id$");
        assertNotEquals(first.value(), second.value(), "Two hashes of the same password must differ");
        System.out.println("[Argon2PasswordHasherTest]    -> OK: prefixe $argon2id$ et sels distincts");

        System.out.println("[Argon2PasswordHasherTest] 2. Verification du mot de passe");
        assertTrue(hasher.matches("dragon-2026", first));
        assertFalse(hasher.matches("wrong-password", first));
        System.out.println("[Argon2PasswordHasherTest]    -> OK: matches() valide et rejette correctement");
    }
}

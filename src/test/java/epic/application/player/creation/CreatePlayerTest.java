package epic.application.player.creation;

import epic.domain.player.repository.DuplicateEmailException;
import epic.domain.player.repository.DuplicatePseudonymException;
import epic.domain.player.security.PasswordHash;
import epic.domain.player.security.PasswordHasher;
import epic.domain.player.security.RawPassword;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreatePlayerTest {

    private static final PasswordHasher FAKE_HASHER = new PasswordHasher() {
        @Override
        public PasswordHash hash(RawPassword rawPassword) {
            return new PasswordHash("$argon2id$fake$" + rawPassword.value());
        }

        @Override
        public boolean matches(String rawPassword, PasswordHash passwordHash) {
            return passwordHash.value().equals("$argon2id$fake$" + rawPassword);
        }
    };

    @Test
    void verifiesAccountCreationAndUniqueness() {
        System.out.println("[CreatePlayerTest] 1. Creation du joueur 'Aria' via CreatePlayer");
        var repo = new InMemoryPlayerRepository();
        var useCase = new CreatePlayer(repo, FAKE_HASHER);
        var player = useCase.execute(new CreatePlayerCommand("Aria", "aria@mail.com", "dragon-2026"));

        System.out.println("[CreatePlayerTest] 2. Verification de la persistance et du hashage");
        assertEquals(player, repo.findById(player.getId()).orElseThrow());
        assertNotEquals("dragon-2026", player.getPasswordHash().value());
        assertTrue(FAKE_HASHER.matches("dragon-2026", player.getPasswordHash()));
        System.out.println("[CreatePlayerTest]    -> OK: joueur persiste avec mot de passe hache");

        System.out.println("[CreatePlayerTest] 3. Rejet d'un pseudonyme en doublon insensible a la casse ('aria')");
        assertThrows(
                DuplicatePseudonymException.class,
                () -> useCase.execute(new CreatePlayerCommand("aria", "other@mail.com", "dragon-2026"))
        );
        System.out.println("[CreatePlayerTest]    -> OK: DuplicatePseudonymException levee");

        System.out.println("[CreatePlayerTest] 4. Rejet d'un courriel en doublon insensible a la casse ('ARIA@MAIL.COM')");
        assertThrows(
                DuplicateEmailException.class,
                () -> useCase.execute(new CreatePlayerCommand("Bram", "ARIA@MAIL.COM", "dragon-2026"))
        );
        System.out.println("[CreatePlayerTest]    -> OK: DuplicateEmailException levee");
    }
}

package epic.application.player.consultation;

import epic.application.player.creation.CreatePlayer;
import epic.application.player.creation.CreatePlayerCommand;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.security.PasswordHash;
import epic.domain.player.security.PasswordHasher;
import epic.domain.player.security.RawPassword;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GetPlayerProfileTest {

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
    void returnsOwnProfileAndRejectsOtherOrMissingPlayer() {
        System.out.println("[GetPlayerProfileTest] 1. Creation de deux joueurs Aria et Bram");
        var players = new InMemoryPlayerRepository();
        var create = new CreatePlayer(players, FAKE_HASHER);
        var aria = create.execute(new CreatePlayerCommand("Aria", "aria@mail.com", "dragon-2026"));
        var bram = create.execute(new CreatePlayerCommand("Bram", "bram@mail.com", "dragon-2026"));
        var getProfile = new GetPlayerProfile(players);

        System.out.println("[GetPlayerProfileTest] 2. Consultation de son propre profil par Aria");
        var loaded = getProfile.execute(aria.getId(), aria.getId());
        assertEquals("Aria", loaded.getPseudonym().value());
        assertEquals("aria@mail.com", loaded.getEmail().value());
        System.out.println("[GetPlayerProfileTest]    -> OK: profil charge = " + loaded.getPseudonym());

        System.out.println("[GetPlayerProfileTest] 3. Tentative de consultation du profil de Bram par Aria");
        assertThrows(ForbiddenActionException.class, () -> getProfile.execute(aria.getId(), bram.getId()));
        System.out.println("[GetPlayerProfileTest]    -> OK: ForbiddenActionException levee");

        System.out.println("[GetPlayerProfileTest] 4. Consultation d'un joueur inexistant");
        assertThrows(PlayerNotFoundException.class, () -> getProfile.execute(aria.getId(), PlayerId.generate()));
        System.out.println("[GetPlayerProfileTest]    -> OK: PlayerNotFoundException levee");
    }
}

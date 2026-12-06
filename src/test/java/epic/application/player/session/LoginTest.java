package epic.application.player.session;

import epic.application.player.creation.CreatePlayer;
import epic.application.player.creation.CreatePlayerCommand;
import epic.domain.player.security.PasswordHash;
import epic.domain.player.security.PasswordHasher;
import epic.domain.player.security.RawPassword;
import epic.infrastructure.persistence.memory.player.InMemoryPlayerRepository;
import epic.infrastructure.security.HmacJwtTokenService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginTest {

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
    void logsInWithCaseInsensitiveEmailAndRejectsInvalidCredentials() {
        System.out.println("[LoginTest] 1. Creation du compte Aria (aria@mail.com)");
        var players = new InMemoryPlayerRepository();
        var tokens = new HmacJwtTokenService();
        var created = new CreatePlayer(players, FAKE_HASHER)
                .execute(new CreatePlayerCommand("Aria", "aria@mail.com", "dragon-2026"));

        var login = new Login(players, FAKE_HASHER, tokens);

        System.out.println("[LoginTest] 2. Connexion avec courriel en majuscules ('ARIA@MAIL.COM')");
        var session = login.execute(new LoginCommand("ARIA@MAIL.COM", "dragon-2026"));
        assertEquals(created.getId(), session.playerId());
        assertTrue(session.token().startsWith("eyJ"));
        assertEquals(created.getId(), tokens.verify(session.token()).orElseThrow());
        System.out.println("[LoginTest]    -> OK: session creee et jeton verifie pour " + session.playerId());

        System.out.println("[LoginTest] 3. Rejet avec meme erreur pour email inconnu et mauvais mot de passe");
        var unknownEmailError = assertThrows(
                InvalidCredentialsException.class,
                () -> login.execute(new LoginCommand("unknown@mail.com", "dragon-2026"))
        );
        var wrongPasswordError = assertThrows(
                InvalidCredentialsException.class,
                () -> login.execute(new LoginCommand("aria@mail.com", "wrong-pass"))
        );
        assertEquals(unknownEmailError.getMessage(), wrongPasswordError.getMessage());
        System.out.println("[LoginTest]    -> OK: meme message d'erreur = '" + wrongPasswordError.getMessage() + "'");

        System.out.println("[LoginTest] 4. Rejet champ absent");
        assertThrows(IllegalArgumentException.class, () -> login.execute(new LoginCommand("", "dragon-2026")));
        assertThrows(IllegalArgumentException.class, () -> login.execute(new LoginCommand("aria@mail.com", "")));
        System.out.println("[LoginTest]    -> OK: IllegalArgumentException levee");
    }
}

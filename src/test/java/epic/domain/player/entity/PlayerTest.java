package epic.domain.player.entity;

import epic.domain.player.identity.Email;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.Pseudonym;
import epic.domain.player.security.PasswordHash;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    private static final Pseudonym PSEUDONYM = new Pseudonym("Arthur");
    private static final Email EMAIL = new Email("arthur@mail.com");
    private static final PasswordHash HASH = new PasswordHash("$argon2id$fake$hash");

    @Test
    void shouldCreatePlayer() {
        System.out.println("[PlayerTest#shouldCreatePlayer] 1. Creation d'un Player avec ID, pseudonyme, courriel et hash");
        PlayerId id = PlayerId.generate();
        Player player = new Player(id, PSEUDONYM, EMAIL, HASH);
        assertEquals(id, player.getId());
        assertEquals(PSEUDONYM, player.getPseudonym());
        assertEquals(EMAIL, player.getEmail());
        assertEquals(HASH, player.getPasswordHash());
        System.out.println("[PlayerTest#shouldCreatePlayer]    -> OK: Player cree id=" + player.getId());
    }

    @Test
    void shouldRejectNullFields() {
        System.out.println("[PlayerTest#shouldRejectNullFields] 1. Rejet des champs null");
        PlayerId id = PlayerId.generate();
        assertThrows(NullPointerException.class, () -> new Player(null, PSEUDONYM, EMAIL, HASH));
        assertThrows(NullPointerException.class, () -> new Player(id, null, EMAIL, HASH));
        assertThrows(NullPointerException.class, () -> new Player(id, PSEUDONYM, null, HASH));
        assertThrows(NullPointerException.class, () -> new Player(id, PSEUDONYM, EMAIL, null));
        System.out.println("[PlayerTest#shouldRejectNullFields]    -> OK: NullPointerException levee");
    }

    @Test
    void shouldIdentifyPlayersById() {
        System.out.println("[PlayerTest#shouldIdentifyPlayersById] 1. Comparaison de deux Player avec meme ID");
        PlayerId id = PlayerId.generate();
        Player first = new Player(id, PSEUDONYM, EMAIL, HASH);
        Player second = new Player(id, PSEUDONYM, EMAIL, HASH);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        System.out.println("[PlayerTest#shouldIdentifyPlayersById]    -> OK: egalite validee pour id=" + id);
    }

    @Test
    void shouldDistinguishDifferentPlayers() {
        System.out.println("[PlayerTest#shouldDistinguishDifferentPlayers] 1. Comparaison de deux Player distincts");
        assertNotEquals(
                new Player(PlayerId.generate(), PSEUDONYM, EMAIL, HASH),
                new Player(PlayerId.generate(), PSEUDONYM, EMAIL, HASH)
        );
        System.out.println("[PlayerTest#shouldDistinguishDifferentPlayers]    -> OK: joueurs distincts");
    }
}

package epic.domain.player.entity;

import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.PlayerName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    @Test
    void shouldCreatePlayer() {
        System.out.println("[PlayerTest#shouldCreatePlayer] 1. Création d'un Player avec ID et nom 'Arthur'");
        PlayerId id = PlayerId.generate();
        PlayerName name = new PlayerName("Arthur");
        Player player = new Player(id, name);
        assertEquals(id, player.getId());
        assertEquals(name, player.getName());
        System.out.println("[PlayerTest#shouldCreatePlayer]    -> OK: Player créé id=" + player.getId() + ", name=" + player.getName());
    }

    @Test
    void shouldRejectNullId() {
        System.out.println("[PlayerTest#shouldRejectNullId] 1. Tentative de création avec ID null");
        assertThrows(NullPointerException.class, () -> new Player(null, new PlayerName("Arthur")));
        System.out.println("[PlayerTest#shouldRejectNullId]    -> OK: NullPointerException levée");
    }

    @Test
    void shouldRejectNullName() {
        System.out.println("[PlayerTest#shouldRejectNullName] 1. Tentative de création avec nom null");
        assertThrows(NullPointerException.class, () -> new Player(PlayerId.generate(), null));
        System.out.println("[PlayerTest#shouldRejectNullName]    -> OK: NullPointerException levée");
    }

    @Test
    void shouldIdentifyPlayersById() {
        System.out.println("[PlayerTest#shouldIdentifyPlayersById] 1. Comparaison de deux Player ayant le même PlayerId");
        PlayerId id = PlayerId.generate();
        Player first = new Player(id, new PlayerName("Arthur"));
        Player second = new Player(id, new PlayerName("Arthur"));
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        System.out.println("[PlayerTest#shouldIdentifyPlayersById]    -> OK: égalité et hashCode identiques pour id=" + id);
    }

    @Test
    void shouldDistinguishDifferentPlayers() {
        System.out.println("[PlayerTest#shouldDistinguishDifferentPlayers] 1. Comparaison de deux Player avec des IDs différents");
        assertNotEquals(
                new Player(PlayerId.generate(), new PlayerName("Arthur")),
                new Player(PlayerId.generate(), new PlayerName("Arthur"))
        );
        System.out.println("[PlayerTest#shouldDistinguishDifferentPlayers]    -> OK: joueurs distincts bien différenciés");
    }
}

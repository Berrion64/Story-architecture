package epic.domain.player.entity;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.identity.PlayerName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PlayerTest {
    @Test void shouldCreatePlayer() { PlayerId id = PlayerId.generate(); PlayerName name = new PlayerName("Arthur"); Player player = new Player(id, name); assertEquals(id, player.getId()); assertEquals(name, player.getName()); }
    @Test void shouldRejectNullId() { assertThrows(NullPointerException.class, () -> new Player(null, new PlayerName("Arthur"))); }
    @Test void shouldRejectNullName() { assertThrows(NullPointerException.class, () -> new Player(PlayerId.generate(), null)); }
    @Test void shouldIdentifyPlayersById() { PlayerId id = PlayerId.generate(); Player first = new Player(id, new PlayerName("Arthur")); Player second = new Player(id, new PlayerName("Arthur")); assertEquals(first, second); assertEquals(first.hashCode(), second.hashCode()); }
    @Test void shouldDistinguishDifferentPlayers() { assertNotEquals(new Player(PlayerId.generate(), new PlayerName("Arthur")), new Player(PlayerId.generate(), new PlayerName("Arthur"))); }
}

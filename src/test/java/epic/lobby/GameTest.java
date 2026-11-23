package epic.lobby;

import epic.lobby.domain.Game;
import epic.lobby.domain.GameId;
import epic.lobby.domain.InvalidGameException;
import epic.lobby.domain.LobbyHero;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static epic.lobby.Fixture.ELDRIN;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.THORIN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameTest {
    private static final GameId PARTIE = new GameId("g-5");

    @Test void unePartieGardeLeGroupeDansLOrdreDuLobby() {
        Game partie = Game.launch(PARTIE, LOBBY, List.of(THORIN, ELDRIN));

        assertEquals(List.of(THORIN, ELDRIN), partie.heroes());
        assertEquals("Thorin, Eldrin", partie.heroNames());
    }

    @Test void unePartieSeLanceDe1A4Heros() {
        List<LobbyHero> cinq = Collections.nCopies(5, THORIN);

        assertThrows(InvalidGameException.class, () -> Game.launch(PARTIE, LOBBY, List.of()));
        assertThrows(InvalidGameException.class, () -> Game.launch(PARTIE, LOBBY, cinq));
    }

    @Test void leGroupeDUnePartieNeSePeutPasModifier() {
        Game partie = Game.launch(PARTIE, LOBBY, List.of(THORIN));

        assertThrows(UnsupportedOperationException.class, () -> partie.heroes().add(ELDRIN));
    }
}

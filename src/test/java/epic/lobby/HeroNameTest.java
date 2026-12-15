package epic.lobby;

import epic.lobby.domain.HeroId;
import epic.lobby.domain.InvalidHeroNameException;
import epic.lobby.domain.InvalidIdentifierException;
import epic.lobby.domain.LobbyHero;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.ARIA;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HeroNameTest {

    @Test void unHerosSansNomEstRefuse() {
        assertThrows(InvalidHeroNameException.class, () -> new LobbyHero(new HeroId("h-1"), " ", ARIA));
    }

    @Test void unHerosSansProprietaireEstRefuse() {
        assertThrows(InvalidIdentifierException.class, () -> new LobbyHero(new HeroId("h-1"), "Thorin", null));
    }
}

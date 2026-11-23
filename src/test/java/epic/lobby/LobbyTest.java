package epic.lobby;

import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.Member;
import epic.lobby.domain.NotHostException;
import epic.lobby.domain.PlayersNotReadyException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.ELDRIN;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.THORIN;
import static epic.lobby.Fixture.lobbyOuBramNAPasChoisi;
import static epic.lobby.Fixture.lobbyPret;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LobbyTest {

    @Test void lHoteLanceLaPartie_leGroupeEstExactementLesHerosSelectionnes() {
        Lobby lobby = lobbyPret();

        assertEquals(List.of(THORIN, ELDRIN), lobby.start(ARIA));
        assertEquals(LobbyState.STARTED, lobby.state());
    }

    @Test void seulLHotePeutLancer() {
        Lobby lobby = lobbyPret();

        assertThrows(NotHostException.class, () -> lobby.start(BRAM));
        assertEquals(LobbyState.OPEN, lobby.state());
    }

    @Test void onNePeutPasLancerTantQuUnMembreNAPasSelectionneDeHeros() {
        Lobby lobby = lobbyOuBramNAPasChoisi();

        assertThrows(PlayersNotReadyException.class, () -> lobby.start(ARIA));
        assertEquals(LobbyState.OPEN, lobby.state());
    }

    @Test void unePartieDejaLanceeNePeutPasEtreRelancee() {
        Lobby lobby = lobbyPret();
        lobby.start(ARIA);

        assertThrows(GameAlreadyStartedException.class, () -> lobby.start(ARIA));
    }

    @Test void unePartiePeutEtreLanceeAvecUnSeulJoueur() {
        Lobby lobby = new Lobby(LOBBY, List.of(Member.withHero(ARIA, THORIN)), LobbyState.OPEN);

        assertEquals(List.of(THORIN), lobby.start(ARIA));
    }
}

package epic.lobby;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.infrastructure.InMemoryLobbyRepository;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.CARA;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.lobbyOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LobbyCreationTest {

    @Test void ouvrirUnLobbyPlaceLeCreateurCommeHoteSansHeros() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        assertEquals(LobbyState.OPEN, lobby.state());
        assertEquals(ARIA, lobby.hostId());
        assertEquals(1, lobby.members().size());
        assertTrue(lobby.members().get(0).hero().isEmpty());
        assertEquals(Lobby.MAX_PLAYERS - 1, lobby.availableSeats());
    }

    @Test void unLobbyOuvertContientSesMembres_etPlusPersonneUneFoisLaPartieLancee() {
        assertTrue(lobbyOf(LobbyState.OPEN, ARIA, BRAM).isOpenWith(BRAM));
        assertFalse(lobbyOf(LobbyState.OPEN, ARIA, BRAM).isOpenWith(CARA));
        assertFalse(lobbyOf(LobbyState.STARTED, ARIA, BRAM).isOpenWith(BRAM));
    }

    @Test void leDepotRetrouveLeLobbyOuvertDUnJoueur() {
        InMemoryLobbyRepository depot = new InMemoryLobbyRepository();
        depot.save(lobbyOf(LobbyState.OPEN, ARIA, BRAM));

        assertEquals(LOBBY, depot.findOpenLobbyOf(BRAM).orElseThrow().id());
        assertTrue(depot.findOpenLobbyOf(CARA).isEmpty());
    }

    @Test void leDepotNeDonneJamaisUnIdentifiantDejaUtilise() {
        InMemoryLobbyRepository depot = new InMemoryLobbyRepository();
        depot.save(Lobby.open(new LobbyId("l-1"), ARIA));

        assertNotEquals("l-1", depot.nextId().value());
        assertNotEquals(depot.nextId(), depot.nextId());
    }
}

package epic.lobby;

import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyClosedException;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayerNotInLobbyException;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class LeaveLobbyTest {

    @Test
    void unMembrePeutQuitter() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);

        lobby.leave(BRAM);

        assertFalse(lobby.containsMember(BRAM));
        assertEquals(1, lobby.members().size());
        assertEquals(3, lobby.availableSeats());
    }

    @Test
    void leDepartDUnMembreNeChangePasLHote() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);

        lobby.leave(BRAM);

        assertEquals(ARIA, lobby.hostId());
    }

    @Test
    void leDepartDeLHoteTransfereSonRole() {
        Lobby lobby = lobbyOf(
                LobbyState.OPEN, ARIA, BRAM, CARA
        );

        lobby.leave(ARIA);

        assertEquals(BRAM, lobby.hostId());
        assertEquals(2, lobby.members().size());
    }

    @Test
    void leDernierMembreFermeLeLobby() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.leave(ARIA);

        assertTrue(lobby.isClosed());
        assertEquals(LobbyState.CLOSED, lobby.state());
        assertTrue(lobby.members().isEmpty());
    }

    @Test
    void unNonMembreNePeutPasQuitter() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        assertThrows(
                PlayerNotInLobbyException.class,
                () -> lobby.leave(BRAM)
        );
    }

    @Test
    void impossibleDeQuitterUnePartieLancee() {
        Lobby lobby = lobbyOf(
                LobbyState.STARTED, ARIA, BRAM
        );

        assertThrows(
                GameAlreadyStartedException.class,
                () -> lobby.leave(BRAM)
        );

        assertEquals(2, lobby.members().size());
    }

    @Test
    void impossibleDeRejoindreUnLobbyFerme() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.leave(ARIA);

        assertThrows(
                LobbyClosedException.class,
                () -> lobby.join(BRAM)
        );
    }

    @Test
    void leHerosSelectionneEstRetireAvecSonJoueur() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);

        lobby.selectHero(BRAM, ELDRIN, heroId -> false);

        lobby.leave(BRAM);
        lobby.join(BRAM);

        assertTrue(lobby.members().get(1).hero().isEmpty());
    }
}
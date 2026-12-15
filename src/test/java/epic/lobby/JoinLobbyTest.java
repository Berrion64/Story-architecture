package epic.lobby;

import epic.lobby.domain.AlreadyMemberException;
import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyFullException;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayerId;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class JoinLobbyTest {

    @Test
    void unJoueurPeutRejoindreUnLobbyOuvert() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.join(BRAM);

        assertEquals(2, lobby.members().size());
        assertTrue(lobby.containsMember(BRAM));
        assertEquals(2, lobby.availableSeats());
    }

    @Test
    void nouveauMembreSansHerosSelectionne() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.join(BRAM);

        assertTrue(
                lobby.members().get(1).hero().isEmpty()
        );
    }

    @Test
    void rejoindreNeChangePasLHote() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.join(BRAM);

        assertEquals(ARIA, lobby.hostId());
    }

    @Test
    void unLobbyPeutAccueillirQuatreJoueurs() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.join(BRAM);
        lobby.join(CARA);
        lobby.join(new PlayerId("p-4"));

        assertEquals(4, lobby.members().size());
        assertEquals(0, lobby.availableSeats());
    }

    @Test
    void cinquiemeJoueurEstRefuse() {
        Lobby lobby = lobbyOf(
                LobbyState.OPEN,
                ARIA,
                BRAM,
                CARA,
                new PlayerId("p-4")
        );

        assertThrows(
                LobbyFullException.class,
                () -> lobby.join(new PlayerId("p-5"))
        );

        assertEquals(4, lobby.members().size());
    }

    @Test
    void membreExistantNePeutPasRejoindreDeuxFois() {
        Lobby lobby = lobbyOf(
                LobbyState.OPEN,
                ARIA,
                BRAM
        );

        assertThrows(
                AlreadyMemberException.class,
                () -> lobby.join(BRAM)
        );

        assertEquals(2, lobby.members().size());
    }

    @Test
    void personneNePeutRejoindreUnePartieLancee() {
        Lobby lobby = lobbyOf(
                LobbyState.STARTED,
                ARIA
        );

        assertThrows(
                GameAlreadyStartedException.class,
                () -> lobby.join(BRAM)
        );

        assertEquals(1, lobby.members().size());
    }

    @Test
    void lesMembresConserventLeurOrdreDArrivee() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.join(CARA);
        lobby.join(BRAM);

        assertEquals(ARIA, lobby.members().get(0).playerId());
        assertEquals(CARA, lobby.members().get(1).playerId());
        assertEquals(BRAM, lobby.members().get(2).playerId());
    }
}
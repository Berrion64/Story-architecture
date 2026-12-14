package epic.lobby;

import epic.lobby.application.ActingForAnotherPlayerException;
import epic.lobby.application.LeaveLobbyUseCase;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.LobbyState;
import epic.lobby.infrastructure.InMemoryLobbyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class LeaveLobbyUseCaseTest {

    private final InMemoryLobbyRepository lobbies =
            new InMemoryLobbyRepository();

    private final LeaveLobbyUseCase useCase =
            new LeaveLobbyUseCase(lobbies);

    @BeforeEach
    void preparer() {
        lobbies.save(
                lobbyOf(LobbyState.OPEN, ARIA, BRAM)
        );
    }

    @Test
    void departEstConserve() {
        useCase.execute(LOBBY, BRAM, BRAM);

        assertFalse(
                lobbies.get(LOBBY).containsMember(BRAM)
        );
    }

    @Test
    void impossibleDeRetirerUnAutreJoueur() {
        assertThrows(
                ActingForAnotherPlayerException.class,
                () -> useCase.execute(LOBBY, ARIA, BRAM)
        );

        assertTrue(
                lobbies.get(LOBBY).containsMember(BRAM)
        );
    }

    @Test
    void dernierDepartSupprimeLeLobby() {
        lobbies.save(Lobby.open(LOBBY, ARIA));

        useCase.execute(LOBBY, ARIA, ARIA);

        assertTrue(lobbies.findById(LOBBY).isEmpty());
    }

    @Test
    void joueurPeutRejoindreUnAutreLobbyApresSonDepart() {
        useCase.execute(LOBBY, BRAM, BRAM);

        assertTrue(lobbies.findOpenLobbyOf(BRAM).isEmpty());
    }

    @Test
    void lobbyInexistantEstRefuse() {
        assertThrows(
                LobbyNotFoundException.class,
                () -> useCase.execute(
                        new LobbyId("l-inconnu"),
                        ARIA,
                        ARIA
                )
        );
    }

    @Test
    void transfertDHoteEstConserve() {
        useCase.execute(LOBBY, ARIA, ARIA);

        assertEquals(BRAM, lobbies.get(LOBBY).hostId());
    }
}
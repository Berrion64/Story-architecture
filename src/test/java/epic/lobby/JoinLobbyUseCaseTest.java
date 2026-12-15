package epic.lobby;

import epic.lobby.application.CreateLobbyUseCase;
import epic.lobby.application.JoinLobbyUseCase;
import epic.lobby.application.LobbyOutput;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.domain.AlreadyInLobbyException;
import epic.lobby.domain.AlreadyMemberException;
import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyFullException;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayerId;
import epic.lobby.domain.PlayerNotFoundException;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class JoinLobbyUseCaseTest {

    private final InMemoryStorage storage =
            InMemoryStorage.empty();

    private JoinLobbyUseCase useCase;
    private CreateLobbyUseCase createLobby;

    @BeforeEach
    void preparer() {
        storage.players().register(ARIA, "Aria");
        storage.players().register(BRAM, "Bram");
        storage.players().register(CARA, "Cara");

        LobbyOutputAssembler assembler =
                new LobbyOutputAssembler(storage.players());

        useCase = new JoinLobbyUseCase(
                storage.lobbies(),
                storage.players(),
                assembler
        );

        createLobby = new CreateLobbyUseCase(
                storage.lobbies(),
                assembler
        );

        storage.lobbies().save(
                Lobby.open(LOBBY, ARIA)
        );
    }

    @Test
    void unJoueurRejointUnLobby() {
        LobbyOutput output = useCase.execute(LOBBY, BRAM);

        assertEquals(2, output.players().size());
        assertEquals(ARIA.value(), output.hostId());
        assertEquals(BRAM.value(),
                output.players().get(1).playerId());
        assertEquals("Bram",
                output.players().get(1).pseudonym());
        assertNull(output.players().get(1).hero());
        assertEquals(2, output.availableSeats());
    }

    @Test
    void adhesionEstConserveeDansLeDepot() {
        useCase.execute(LOBBY, BRAM);

        assertTrue(
                storage.lobbies().get(LOBBY)
                        .containsMember(BRAM)
        );
    }

    @Test
    void lobbyInexistantEstRefuse() {
        assertThrows(
                LobbyNotFoundException.class,
                () -> useCase.execute(
                        new LobbyId("l-inconnu"),
                        BRAM
                )
        );
    }

    @Test
    void joueurInconnuEstRefuse() {
        assertThrows(
                PlayerNotFoundException.class,
                () -> useCase.execute(
                        LOBBY,
                        new PlayerId("p-inconnu")
                )
        );

        assertEquals(
                1,
                storage.lobbies().get(LOBBY)
                        .members().size()
        );
    }

    @Test
    void joueurDejaMembreEstRefuse() {
        useCase.execute(LOBBY, BRAM);

        assertThrows(
                AlreadyMemberException.class,
                () -> useCase.execute(LOBBY, BRAM)
        );
    }

    @Test
    void joueurDansUnAutreLobbyOuvertEstRefuse() {
        createLobby.execute(BRAM);

        assertThrows(
                AlreadyInLobbyException.class,
                () -> useCase.execute(LOBBY, BRAM)
        );

        assertFalse(
                storage.lobbies().get(LOBBY)
                        .containsMember(BRAM)
        );
    }

    @Test
    void lobbyPleinEstRefuse() {
        storage.lobbies().save(
                lobbyOf(
                        LobbyState.OPEN,
                        ARIA,
                        CARA,
                        new PlayerId("p-4"),
                        new PlayerId("p-5")
                )
        );

        assertThrows(
                LobbyFullException.class,
                () -> useCase.execute(LOBBY, BRAM)
        );
    }

    @Test
    void lobbyDejaLanceEstRefuse() {
        storage.lobbies().save(
                lobbyOf(LobbyState.STARTED, ARIA)
        );

        assertThrows(
                GameAlreadyStartedException.class,
                () -> useCase.execute(LOBBY, BRAM)
        );
    }

    @Test
    void joueurDansUnLobbyLancePeutRejoindreUnLobbyOuvert() {
        storage.lobbies().save(
                new Lobby(
                        new LobbyId("l-ancien"),
                        java.util.List.of(
                                epic.lobby.domain.Member
                                        .withoutHero(BRAM)
                        ),
                        LobbyState.STARTED
                )
        );

        LobbyOutput output = useCase.execute(LOBBY, BRAM);

        assertEquals(2, output.players().size());
    }

    @Test
    void joueurAyantRejointNePeutPasCreerUnAutreLobby() {
        useCase.execute(LOBBY, BRAM);

        assertThrows(
                AlreadyInLobbyException.class,
                () -> createLobby.execute(BRAM)
        );
    }

    @Test
    void creationRefuseeNeLaissePasDeLobby() {
        PlayerId inconnu = new PlayerId("p-inconnu");

        assertThrows(
                PlayerNotFoundException.class,
                () -> createLobby.execute(inconnu)
        );

        assertTrue(
                storage.lobbies()
                        .findOpenLobbyOf(inconnu)
                        .isEmpty()
        );
    }
}
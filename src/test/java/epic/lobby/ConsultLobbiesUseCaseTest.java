package epic.lobby;

import epic.lobby.application.GetLobbyUseCase;
import epic.lobby.application.ListLobbiesUseCase;
import epic.lobby.application.LobbyOutput;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.application.LobbySummaryOutput;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayerId;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class ConsultLobbiesUseCaseTest {

    private final InMemoryStorage storage =
            InMemoryStorage.empty();

    private ListLobbiesUseCase listLobbies;
    private GetLobbyUseCase getLobby;

    @BeforeEach
    void preparer() {
        storage.players().register(ARIA, "Aria");
        storage.players().register(BRAM, "Bram");
        storage.players().register(CARA, "Cara");

        listLobbies = new ListLobbiesUseCase(
                storage.lobbies()
        );

        getLobby = new GetLobbyUseCase(
                storage.lobbies(),
                new LobbyOutputAssembler(storage.players())
        );
    }

    @Test
    void aucunLobbyDisponible() {
        assertTrue(listLobbies.execute().isEmpty());
    }

    @Test
    void lobbyOuvertApparaitDansLaListe() {
        storage.lobbies().save(Lobby.open(LOBBY, ARIA));

        List<LobbySummaryOutput> resultats =
                listLobbies.execute();

        assertEquals(1, resultats.size());

        LobbySummaryOutput lobby = resultats.get(0);

        assertEquals(LOBBY.value(), lobby.id());
        assertEquals(ARIA.value(), lobby.hostId());
        assertEquals(1, lobby.playerCount());
        assertEquals(4, lobby.maxPlayers());
    }

    @Test
    void lobbyPleinEstExclu() {
        storage.lobbies().save(
                lobbyOf(
                        LobbyState.OPEN,
                        ARIA,
                        BRAM,
                        CARA,
                        new PlayerId("p-4")
                )
        );

        assertTrue(listLobbies.execute().isEmpty());
    }

    @Test
    void lobbyLanceEstExclu() {
        storage.lobbies().save(
                lobbyOf(LobbyState.STARTED, ARIA)
        );

        assertTrue(listLobbies.execute().isEmpty());
    }

    @Test
    void lobbyFermeEstExclu() {
        Lobby lobby = Lobby.open(LOBBY, ARIA);

        lobby.leave(ARIA);

        storage.lobbies().save(lobby);

        assertTrue(listLobbies.execute().isEmpty());
    }

    @Test
    void consulterLeDetailDuLobby() {
        Lobby lobby = lobbyOf(
                LobbyState.OPEN, ARIA, BRAM
        );

        lobby.selectHero(ARIA, THORIN, heroId -> false);

        storage.lobbies().save(lobby);

        LobbyOutput output = getLobby.execute(LOBBY);

        assertEquals("OPEN", output.state());
        assertEquals(ARIA.value(), output.hostId());
        assertEquals(2, output.players().size());
        assertEquals("Aria", output.players().get(0).pseudonym());
        assertEquals("Thorin", output.players().get(0).hero().name());
        assertNull(output.players().get(1).hero());
    }

    @Test
    void consulterUnLobbyInexistantEstRefuse() {
        assertThrows(
                LobbyNotFoundException.class,
                () -> getLobby.execute(
                        new LobbyId("l-inconnu")
                )
        );
    }

    @Test
    void unLobbyLanceResteConsultable() {
        storage.lobbies().save(
                lobbyOf(LobbyState.STARTED, ARIA)
        );

        assertEquals(
                "STARTED",
                getLobby.execute(LOBBY).state()
        );
    }
}
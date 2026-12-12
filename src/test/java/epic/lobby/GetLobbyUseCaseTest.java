package epic.lobby;

import epic.lobby.application.GetLobbyUseCase;
import epic.lobby.application.LobbyOutput;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.LobbyState;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.THORIN;
import static epic.lobby.Fixture.lobbyOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GetLobbyUseCaseTest {
    private static final ActiveGames AUCUNE_PARTIE = heroId -> false;
    private final InMemoryStorage storage = InMemoryStorage.empty();
    private GetLobbyUseCase useCase;

    @BeforeEach void preparer() {
        storage.players().register(ARIA, "Aria");
        storage.players().register(BRAM, "Bram");
        useCase = new GetLobbyUseCase(storage.lobbies(), new LobbyOutputAssembler(storage.players()));
    }

    @Test void laConsultationMontreLHoteLesMembresLeursHerosEtLesPlacesLibres() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);
        lobby.selectHero(ARIA, THORIN, AUCUNE_PARTIE);
        storage.lobbies().save(lobby);

        LobbyOutput consulte = useCase.execute(LOBBY);

        assertEquals("l-12", consulte.id());
        assertEquals("OPEN", consulte.state());
        assertEquals("p-7f3a", consulte.hostId());
        assertEquals("Aria", consulte.players().get(0).pseudonym());
        assertEquals("Thorin", consulte.players().get(0).hero().name());
        assertEquals("Bram", consulte.players().get(1).pseudonym());
        assertNull(consulte.players().get(1).hero());
        assertEquals(2, consulte.availableSeats());
    }

    @Test void laConsultationMontreQueLaPartieEstLancee() {
        storage.lobbies().save(lobbyOf(LobbyState.STARTED, ARIA));

        assertEquals("STARTED", useCase.execute(LOBBY).state());
    }

    @Test void unLobbyInexistantEstIntrouvable() {
        assertThrows(LobbyNotFoundException.class, () -> useCase.execute(new LobbyId("l-999")));
    }
}

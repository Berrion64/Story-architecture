package epic.lobby;

import epic.lobby.application.ListJoinableLobbiesUseCase;
import epic.lobby.application.LobbySummaryOutput;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.Member;
import epic.lobby.domain.PlayerId;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.CARA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListJoinableLobbiesUseCaseTest {
    private static final PlayerId DARO = new PlayerId("p-d555");
    private final InMemoryStorage storage = InMemoryStorage.empty();
    private final ListJoinableLobbiesUseCase useCase = new ListJoinableLobbiesUseCase(storage.lobbies());

    private void lobby(String id, LobbyState state, PlayerId... players) {
        storage.lobbies().save(new Lobby(new LobbyId(id), List.of(players).stream().map(Member::withoutHero).toList(),
                state));
    }

    @Test void laListeMontreLesLobbysOuvertsAvecLHoteEtLeNombreDeJoueursSur4() {
        lobby("l-12", LobbyState.OPEN, ARIA, BRAM);
        lobby("l-15", LobbyState.OPEN, CARA);

        List<LobbySummaryOutput> lobbys = useCase.execute();

        assertEquals(List.of(new LobbySummaryOutput("l-12", "p-7f3a", 2, 4),
                new LobbySummaryOutput("l-15", "p-c204", 1, 4)), lobbys);
    }

    @Test void unLobbyPleinNApparaitPas() {
        lobby("l-12", LobbyState.OPEN, ARIA, BRAM, CARA, DARO);

        assertTrue(useCase.execute().isEmpty());
    }

    @Test void unLobbyDontLaPartieEstLanceeNApparaitPas() {
        lobby("l-12", LobbyState.STARTED, ARIA);

        assertTrue(useCase.execute().isEmpty());
    }

    @Test void sansLobbyLaListeEstVide() {
        assertTrue(useCase.execute().isEmpty());
    }

    @Test void unLobbyEstRejoignableSeulementSIlEstOuvertEtPasPlein() {
        assertTrue(new Lobby(new LobbyId("l-1"), List.of(Member.withoutHero(ARIA)), LobbyState.OPEN).isJoinable());
        assertFalse(new Lobby(new LobbyId("l-2"), List.of(Member.withoutHero(ARIA)), LobbyState.STARTED).isJoinable());
        assertFalse(new Lobby(new LobbyId("l-3"), List.of(Member.withoutHero(ARIA), Member.withoutHero(BRAM),
                Member.withoutHero(CARA), Member.withoutHero(DARO)), LobbyState.OPEN).isJoinable());
    }
}

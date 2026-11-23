package epic.lobby;

import epic.lobby.application.GameHeroOutput;
import epic.lobby.application.GameOutput;
import epic.lobby.application.LaunchGameCommand;
import epic.lobby.application.LaunchGameUseCase;
import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.GameId;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayersNotReadyException;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.lobbyOuBramNAPasChoisi;
import static epic.lobby.Fixture.lobbyPret;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaunchGameUseCaseTest {
    private static final int LANCEMENTS = 8;
    private static final GameId PREMIERE_PARTIE = new GameId("g-1");

    private final InMemoryStorage storage = InMemoryStorage.empty();
    private final LaunchGameUseCase useCase =
            new LaunchGameUseCase(storage.lobbies(), storage.games(), storage.eventLog());

    @Test void lancerCreeLaPartieAvecLeGroupe_verrouilleLeLobby_etJournaliseLeDebut() {
        storage.lobbies().save(lobbyPret());

        GameOutput partie = useCase.execute(new LaunchGameCommand(LOBBY, ARIA));

        assertEquals("l-12", partie.lobbyId());
        assertEquals(List.of("h-3", "h-8"), partie.heroes().stream().map(GameHeroOutput::id).toList());
        assertEquals("p-91bc", partie.heroes().get(1).playerId());
        assertTrue(storage.games().findById(new GameId(partie.id())).isPresent());
        assertEquals(LobbyState.STARTED, storage.lobbies().get(LOBBY).state());
        assertEquals(List.of("La partie commence avec Thorin, Eldrin."),
                storage.eventLog().messagesOf(new GameId(partie.id())));
    }

    @Test void unRefusNeCreeAucunePartie() {
        storage.lobbies().save(lobbyOuBramNAPasChoisi());

        assertThrows(PlayersNotReadyException.class, () -> useCase.execute(new LaunchGameCommand(LOBBY, ARIA)));
        assertTrue(storage.games().findById(PREMIERE_PARTIE).isEmpty());
    }

    @Test void unLobbyInexistantEstIntrouvable() {
        assertThrows(LobbyNotFoundException.class,
                () -> useCase.execute(new LaunchGameCommand(new LobbyId("l-999"), ARIA)));
    }

    @Test void deuxLancementsSimultanesNeCreentQuUnePartie() throws Exception {
        storage.lobbies().save(lobbyPret());
        ExecutorService executeur = Executors.newFixedThreadPool(LANCEMENTS);

        List<Future<Boolean>> resultats = executeur.invokeAll(Collections.nCopies(LANCEMENTS, this::lancerParAria));
        executeur.shutdown();

        assertEquals(1, resultats.stream().filter(LaunchGameUseCaseTest::reussi).count());
        assertTrue(storage.games().findById(PREMIERE_PARTIE).isPresent());
        assertTrue(storage.games().findById(new GameId("g-2")).isEmpty());
    }

    private boolean lancerParAria() {
        try {
            useCase.execute(new LaunchGameCommand(LOBBY, ARIA));
            return true;
        } catch (GameAlreadyStartedException refus) {
            return false;
        }
    }

    private static boolean reussi(Future<Boolean> resultat) {
        try {
            return resultat.get();
        } catch (Exception erreur) {
            return false;
        }
    }
}

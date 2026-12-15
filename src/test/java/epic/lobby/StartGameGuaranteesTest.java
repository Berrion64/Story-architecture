package epic.lobby;

import epic.infrastructure.DepotsMemoire;
import epic.lobby.application.StartGameUseCase;
import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayersNotReadyException;
import epic.lobby.infrastructure.ActiveGamesAdapter;
import epic.lobby.infrastructure.GameCreatorAdapter;
import epic.lobby.infrastructure.InMemoryLobbyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.ELDRIN;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.THORIN;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StartGameGuaranteesTest {

    private static final int LANCEMENTS = 8;

    private final InMemoryLobbyRepository lobbies = new InMemoryLobbyRepository();
    private final DepotsMemoire parties = new DepotsMemoire();
    private final ActiveGamesAdapter activeGames = new ActiveGamesAdapter(parties);
    private final StartGameUseCase useCase =
            new StartGameUseCase(lobbies, activeGames, new GameCreatorAdapter(parties));

    private Lobby lobby;

    @BeforeEach
    void preparer() {
        lobby = Lobby.open(LOBBY, ARIA);
        lobby.selectHero(ARIA, THORIN, activeGames);
        lobbies.save(lobby);
    }

    @Test
    void unRefusNeCreeAucunePartie() {
        lobby.join(BRAM);

        assertThrows(PlayersNotReadyException.class, () -> useCase.execute(LOBBY, ARIA));

        assertTrue(parties.trouverPartieDuHeros(THORIN.id().value()).isEmpty());
        assertEquals(LobbyState.OPEN, lobby.state());
    }

    @Test
    void laPartieGardeLeGroupeDansLOrdreDuLobby() {
        lobby.join(BRAM);
        lobby.selectHero(BRAM, ELDRIN, activeGames);

        String partieId = useCase.execute(LOBBY, ARIA).id();

        assertEquals(
                List.of(THORIN.id().value(), ELDRIN.id().value()),
                parties.obtenirPartie(partieId).getGroupe()
        );
    }

    @Test
    void deuxLancementsSimultanesNeCreentQuUnePartie() throws Exception {
        ExecutorService executeur = Executors.newFixedThreadPool(LANCEMENTS);

        List<Future<Boolean>> resultats =
                executeur.invokeAll(Collections.nCopies(LANCEMENTS, (Callable<Boolean>) this::lancerParAria));
        executeur.shutdown();

        long reussites = resultats.stream().filter(StartGameGuaranteesTest::reussi).count();
        assertEquals(1L, reussites);
        assertTrue(parties.trouverPartieDuHeros(THORIN.id().value()).isPresent());
        assertEquals(LobbyState.STARTED, lobby.state());
    }

    private boolean lancerParAria() {
        try {
            useCase.execute(LOBBY, ARIA);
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

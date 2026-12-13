package epic.lobby;

import epic.lobby.application.CreateLobbyUseCase;
import epic.lobby.application.LobbyOutput;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.domain.AlreadyInLobbyException;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayerId;
import epic.lobby.domain.PlayerNotFoundException;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.CARA;
import static epic.lobby.Fixture.lobbyOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateLobbyUseCaseTest {
    private final InMemoryStorage storage = InMemoryStorage.empty();
    private CreateLobbyUseCase useCase;

    @BeforeEach void preparer() {
        storage.players().register(ARIA, "Aria");
        storage.players().register(BRAM, "Bram");
        storage.players().register(CARA, "Cara");
        useCase = new CreateLobbyUseCase(storage.lobbies(), new LobbyOutputAssembler(storage.players()));
    }

    @Test void leCreateurDevientLHoteEtLeSeulMembreDuLobbyOuvert() {
        LobbyOutput lobby = useCase.execute(CARA);

        assertEquals("OPEN", lobby.state());
        assertEquals("p-c204", lobby.hostId());
        assertEquals(1, lobby.players().size());
        assertEquals("Cara", lobby.players().get(0).pseudonym());
        assertNull(lobby.players().get(0).hero());
        assertEquals(3, lobby.availableSeats());
    }

    @Test void leLobbyCreeEstConservePourLesAppelsSuivants() {
        LobbyOutput lobby = useCase.execute(CARA);

        assertEquals(CARA, storage.lobbies().get(new LobbyId(lobby.id())).hostId());
    }

    @Test void chaqueLobbyRecoitUnIdentifiantDifferent() {
        LobbyOutput premier = useCase.execute(ARIA);
        LobbyOutput second = useCase.execute(BRAM);

        assertNotEquals(premier.id(), second.id());
    }

    @Test void unJoueurDejaDansUnLobbyOuvertNePeutPasEnCreerUnAutre() {
        storage.lobbies().save(lobbyOf(LobbyState.OPEN, ARIA, BRAM));

        assertThrows(AlreadyInLobbyException.class, () -> useCase.execute(BRAM));
    }

    @Test void unJoueurDontLaPartieEstLanceePeutCreerUnNouveauLobby() {
        storage.lobbies().save(lobbyOf(LobbyState.STARTED, ARIA));

        assertEquals("p-7f3a", useCase.execute(ARIA).hostId());
    }

    @Test void unJoueurInconnuEstRefuse() {
        assertThrows(PlayerNotFoundException.class,
                () -> useCase.execute(new PlayerId("p-inconnu")));
    }

    @Test void deuxCreationsSimultaneesParLeMemeJoueurNeCreentQuUnLobby() throws InterruptedException {
        ExecutorService threads = Executors.newFixedThreadPool(8);
        CountDownLatch depart = new CountDownLatch(1);
        Set<String> crees = ConcurrentHashMap.newKeySet();
        for (int i = 0; i < 8; i++) {
            threads.submit(() -> {
                depart.await();
                crees.add(useCase.execute(CARA).id());
                return null;
            });
        }

        depart.countDown();
        threads.shutdown();
        assertTrue(threads.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(1, crees.size());
    }
}

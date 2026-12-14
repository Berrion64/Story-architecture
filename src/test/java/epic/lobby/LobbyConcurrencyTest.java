package epic.lobby;

import epic.lobby.application.CreateLobbyUseCase;
import epic.lobby.application.JoinLobbyUseCase;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.domain.AlreadyInLobbyException;
import epic.lobby.domain.AlreadyMemberException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyFullException;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.PlayerId;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static epic.lobby.Fixture.*;
import static org.junit.jupiter.api.Assertions.*;

class LobbyConcurrencyTest {

    private final InMemoryStorage storage =
            InMemoryStorage.empty();

    private CreateLobbyUseCase createLobby;
    private JoinLobbyUseCase joinLobby;

    @BeforeEach
    void preparer() {
        storage.players().register(ARIA, "Aria");
        storage.players().register(BRAM, "Bram");
        storage.players().register(CARA, "Cara");

        LobbyOutputAssembler assembler =
                new LobbyOutputAssembler(storage.players());

        createLobby = new CreateLobbyUseCase(
                storage.lobbies(),
                assembler
        );

        joinLobby = new JoinLobbyUseCase(
                storage.lobbies(),
                storage.players(),
                assembler
        );

        storage.lobbies().save(
                Lobby.open(LOBBY, ARIA)
        );
    }

    @Test
    void creationEtAdhesionSimultanees()
            throws Exception {

        List<Boolean> resultats = executerEnParallele(
                List.of(
                        () -> {
                            createLobby.execute(BRAM);
                            return true;
                        },
                        () -> {
                            joinLobby.execute(LOBBY, BRAM);
                            return true;
                        }
                )
        );

        assertEquals(1, nombreSucces(resultats));

        assertTrue(
                storage.lobbies()
                        .findOpenLobbyOf(BRAM)
                        .isPresent()
        );
    }

    @Test
    void deuxAdhesionsDansDesLobbysDifferents()
            throws Exception {

        LobbyId autreLobby = new LobbyId("l-autre");

        storage.lobbies().save(
                Lobby.open(autreLobby, CARA)
        );

        List<Boolean> resultats = executerEnParallele(
                List.of(
                        () -> {
                            joinLobby.execute(LOBBY, BRAM);
                            return true;
                        },
                        () -> {
                            joinLobby.execute(autreLobby, BRAM);
                            return true;
                        }
                )
        );

        assertEquals(1, nombreSucces(resultats));

        boolean premier = storage.lobbies()
                .get(LOBBY)
                .containsMember(BRAM);

        boolean second = storage.lobbies()
                .get(autreLobby)
                .containsMember(BRAM);

        assertNotEquals(premier, second);
    }

    @Test
    void adhesionsSimultaneesDuMemeJoueur()
            throws Exception {

        List<Boolean> resultats = executerEnParallele(
                List.of(
                        () -> {
                            joinLobby.execute(LOBBY, BRAM);
                            return true;
                        },
                        () -> {
                            joinLobby.execute(LOBBY, BRAM);
                            return true;
                        }
                )
        );

        assertEquals(1, nombreSucces(resultats));

        assertEquals(
                2,
                storage.lobbies().get(LOBBY)
                        .members().size()
        );
    }

    @Test
    void adhesionsSimultaneesRespectentLaCapacite()
            throws Exception {

        List<Callable<Boolean>> actions =
                new ArrayList<>();

        for (int i = 0; i < 8; i++) {
            PlayerId joueur =
                    new PlayerId("p-concurrent-" + i);

            storage.players().register(
                    joueur,
                    "Joueur" + i
            );

            actions.add(() -> {
                joinLobby.execute(LOBBY, joueur);
                return true;
            });
        }

        List<Boolean> resultats =
                executerEnParallele(actions);

        assertEquals(3, nombreSucces(resultats));

        Lobby lobby = storage.lobbies().get(LOBBY);

        assertEquals(4, lobby.members().size());
        assertEquals(0, lobby.availableSeats());
    }

    private long nombreSucces(List<Boolean> resultats) {
        return resultats.stream()
                .filter(Boolean::booleanValue)
                .count();
    }

    private List<Boolean> executerEnParallele(
            List<Callable<Boolean>> actions
    ) throws Exception {

        ExecutorService threads =
                Executors.newFixedThreadPool(actions.size());

        CountDownLatch depart = new CountDownLatch(1);

        List<Future<Boolean>> futures =
                new ArrayList<>();

        try {
            for (Callable<Boolean> action : actions) {
                futures.add(threads.submit(() -> {
                    depart.await();

                    try {
                        return action.call();
                    } catch (AlreadyInLobbyException
                             | AlreadyMemberException
                             | LobbyFullException exception) {
                        return false;
                    }
                }));
            }

            depart.countDown();

            List<Boolean> resultats = new ArrayList<>();

            for (Future<Boolean> future : futures) {
                resultats.add(
                        future.get(10, TimeUnit.SECONDS)
                );
            }

            return resultats;

        } finally {
            threads.shutdownNow();
        }
    }
}
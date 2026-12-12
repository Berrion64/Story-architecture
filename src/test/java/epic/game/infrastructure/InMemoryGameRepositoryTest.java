package epic.game.infrastructure;

import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryGameRepositoryTest {

    private InMemoryGameRepository repository;
    private Game game;

    @BeforeEach
    void setUp() {
        repository = new InMemoryGameRepository();
        game = createGame("g-1", "l-1");
    }

    @Test
    void givenEmptyRepository_whenFindingById_thenReturnsEmpty() {
        assertThat(repository.findById(new GameId("g-1")))
                .isEmpty();
    }

    @Test
    void givenEmptyRepository_whenFindingByLobbyId_thenReturnsEmpty() {
        assertThat(repository.findByLobbyId("l-1"))
                .isEmpty();
    }

    @Test
    void givenGame_whenSaving_thenCanFindById() {
        repository.save(game);

        assertThat(repository.findById(game.id()))
                .hasValue(game);
    }

    @Test
    void givenGame_whenSaving_thenCanFindByLobbyId() {
        repository.save(game);

        assertThat(repository.findByLobbyId("l-1"))
                .hasValue(game);
    }

    @Test
    void givenSavedGame_whenFindingUnknownId_thenReturnsEmpty() {
        repository.save(game);

        assertThat(repository.findById(new GameId("g-99")))
                .isEmpty();
    }

    @Test
    void givenSavedGame_whenFindingUnknownLobby_thenReturnsEmpty() {
        repository.save(game);

        assertThat(repository.findByLobbyId("l-99"))
                .isEmpty();
    }

    @Test
    void givenMultipleGames_whenFindingById_thenReturnsCorrectGame() {
        Game secondGame = createGame("g-2", "l-2");

        repository.save(game);
        repository.save(secondGame);

        assertThat(repository.findById(game.id()))
                .hasValue(game);

        assertThat(repository.findById(secondGame.id()))
                .hasValue(secondGame);
    }

    @Test
    void givenMultipleGames_whenFindingByLobbyId_thenReturnsCorrectGame() {
        Game secondGame = createGame("g-2", "l-2");

        repository.save(game);
        repository.save(secondGame);

        assertThat(repository.findByLobbyId("l-1"))
                .hasValue(game);

        assertThat(repository.findByLobbyId("l-2"))
                .hasValue(secondGame);
    }

    @Test
    void givenExistingGameId_whenSavingReplacement_thenUpdatesGame() {
        repository.save(game);

        Game replacement = createGame("g-1", "l-1");

        repository.save(replacement);

        assertThat(repository.findById(game.id()).orElseThrow())
                .isSameInstanceAs(replacement);
    }

    @Test
    void givenNullGame_whenSaving_thenThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void givenSeparateRepositories_whenSavingGame_thenStorageIsIndependent() {
        InMemoryGameRepository secondRepository =
                new InMemoryGameRepository();

        repository.save(game);

        assertThat(secondRepository.findById(game.id()))
                .isEmpty();
    }

    private Game createGame(String gameId, String lobbyId) {
        GameParticipant firstParticipant = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        GameParticipant secondParticipant = new GameParticipant(
                "h-2",
                "Eldrin",
                "p-2",
                1,
                HitPoints.full(10)
        );

        return new Game(
                new GameId(gameId),
                lobbyId,
                List.of(firstParticipant, secondParticipant)
        );
    }
}

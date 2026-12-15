package epic.game.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameTest {

    private GameId gameId;
    private GameParticipant firstParticipant;
    private GameParticipant secondParticipant;

    @BeforeEach
    void setUp() {
        gameId = new GameId("g-1");

        firstParticipant = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        secondParticipant = new GameParticipant(
                "h-2",
                "Eldrin",
                "p-2",
                1,
                HitPoints.full(10)
        );
    }

    @Test
    void givenValidParticipants_whenCreatingGame_thenStoresIdentifiers() {
        Game game = createGame();

        assertThat(game.id()).isEqualTo(gameId);
        assertThat(game.lobbyId()).isEqualTo("l-1");
    }

    @Test
    void givenNewGame_whenCheckingMode_thenIsFreeForAll() {
        Game game = createGame();

        assertThat(game.mode()).isEqualTo(GameMode.FREE_FOR_ALL);
    }

    @Test
    void givenNewGame_whenCheckingState_thenIsInProgress() {
        Game game = createGame();

        assertThat(game.state()).isEqualTo(GameState.IN_PROGRESS);
    }

    @Test
    void givenNewGame_whenCheckingWinner_thenReturnsNull() {
        Game game = createGame();

        assertThat(game.winnerHeroId()).isNull();
    }

    @Test
    void givenNewGame_whenCheckingCompletion_thenReturnsFalse() {
        Game game = createGame();

        assertThat(game.isFinished()).isFalse();
    }

    @Test
    void givenSelectedParticipants_whenCreatingGame_thenContainsExactlyParticipants() {
        Game game = createGame();

        assertThat(game.participants())
                .containsExactly(firstParticipant, secondParticipant);
    }

    @Test
    void givenReducedHitPoints_whenCreatingGame_thenRestoresHitPoints() {
        GameParticipant injuredParticipant = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                new HitPoints(5, 24)
        );

        Game game = new Game(
                gameId,
                "l-1",
                List.of(injuredParticipant, secondParticipant)
        );

        assertThat(game.participants().getFirst().hitPoints())
                .isEqualTo(HitPoints.full(24));
    }

    @Test
    void givenExistingPlayer_whenCheckingMembership_thenReturnsTrue() {
        Game game = createGame();

        assertThat(game.containsPlayer("p-1")).isTrue();
    }

    @Test
    void givenUnknownPlayer_whenCheckingMembership_thenReturnsFalse() {
        Game game = createGame();

        assertThat(game.containsPlayer("p-99")).isFalse();
    }

    @Test
    void givenExistingHero_whenCheckingMembership_thenReturnsTrue() {
        Game game = createGame();

        assertThat(game.containsHero("h-1")).isTrue();
    }

    @Test
    void givenUnknownHero_whenCheckingMembership_thenReturnsFalse() {
        Game game = createGame();

        assertThat(game.containsHero("h-99")).isFalse();
    }

    @Test
    void givenEmptyParticipants_whenCreatingGame_thenThrowsException() {
        assertThrows(
                NotEnoughPlayersException.class,
                () -> new Game(gameId, "l-1", List.of())
        );
    }

    @Test
    void givenFourParticipants_whenCreatingGame_thenAcceptsParticipants() {
        List<GameParticipant> participants = List.of(
                firstParticipant,
                secondParticipant,
                createParticipant(3),
                createParticipant(4)
        );

        Game game = new Game(gameId, "l-1", participants);

        assertThat(game.participants()).hasSize(4);
    }

    @Test
    void givenFiveParticipants_whenCreatingGame_thenThrowsException() {
        List<GameParticipant> participants = List.of(
                firstParticipant,
                secondParticipant,
                createParticipant(3),
                createParticipant(4),
                createParticipant(5)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(gameId, "l-1", participants)
        );
    }

    @Test
    void givenDuplicateHero_whenCreatingGame_thenThrowsException() {
        GameParticipant duplicateHero = new GameParticipant(
                "h-1", "Thorin", "p-3", 2,
                HitPoints.full(24)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(
                        gameId,
                        "l-1",
                        List.of(firstParticipant, duplicateHero)
                )
        );
    }

    @Test
    void givenDuplicatePlayer_whenCreatingGame_thenThrowsException() {
        GameParticipant duplicatePlayer = new GameParticipant(
                "h-3", "Aragorn", "p-1", 1,
                HitPoints.full(12)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(
                        gameId,
                        "l-1",
                        List.of(firstParticipant, duplicatePlayer)
                )
        );
    }

    @Test
    void givenGame_whenAddingParticipantDirectly_thenThrowsException() {
        Game game = createGame();

        assertThrows(
                UnsupportedOperationException.class,
                () -> game.participants().add(createParticipant(3))
        );
    }

    @Test
    void givenGame_whenRemovingParticipantDirectly_thenThrowsException() {
        Game game = createGame();

        assertThrows(
                UnsupportedOperationException.class,
                () -> game.participants().remove(firstParticipant)
        );
    }

    @Test
    void givenOriginalList_whenModifyingList_thenGameRemainsUnchanged() {
        List<GameParticipant> participants = new ArrayList<>(
                List.of(firstParticipant, secondParticipant)
        );

        Game game = new Game(gameId, "l-1", participants);

        participants.clear();

        assertThat(game.participants()).hasSize(2);
    }

    @Test
    void givenEmptyLobbyId_whenCreatingGame_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(
                        gameId,
                        "",
                        List.of(firstParticipant, secondParticipant)
                )
        );
    }

    @Test
    void givenNullGameId_whenCreatingGame_thenThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> new Game(
                        null,
                        "l-1",
                        List.of(firstParticipant, secondParticipant)
                )
        );
    }

    private Game createGame() {
        return new Game(
                gameId,
                "l-1",
                List.of(firstParticipant, secondParticipant)
        );
    }

    private GameParticipant createParticipant(int number) {
        return new GameParticipant(
                "h-" + number,
                "Hero " + number,
                "p-" + number,
                1,
                HitPoints.full(12)
        );
    }

    @Test
    void givenOneParticipant_whenCreatingGame_thenThrowsNotEnoughPlayersException() {
        GameParticipant hero = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        assertThrows(
                NotEnoughPlayersException.class,
                () -> new Game(
                        new GameId("g-1"),
                        "l-1",
                        List.of(hero)
                )
        );
    }

    @Test
    void givenTwoParticipants_whenCreatingGame_thenGameIsInProgress() {
        Game game = new Game(
                new GameId("g-1"),
                "l-1",
                List.of(
                        new GameParticipant(
                                "h-1",
                                "Thorin",
                                "p-1",
                                2,
                                HitPoints.full(24)
                        ),
                        new GameParticipant(
                                "h-2",
                                "Eldrin",
                                "p-2",
                                1,
                                HitPoints.full(10)
                        )
                )
        );

        assertThat(game.state()).isEqualTo(GameState.IN_PROGRESS);
        assertThat(game.participants()).hasSize(2);
    }
}

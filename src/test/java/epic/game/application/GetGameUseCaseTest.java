package epic.game.application;

import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameParticipant;
import epic.game.domain.GameRepository;
import epic.game.domain.HitPoints;
import epic.game.domain.GameNotFoundException;
import epic.game.domain.GameAccessForbiddenException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetGameUseCaseTest {

    private static final GameId GAME_ID = new GameId("g-1");
    private static final String LOBBY_ID = "l-1";
    private static final String FIRST_PLAYER_ID = "p-1";
    private static final String SECOND_PLAYER_ID = "p-2";
    private static final String UNKNOWN_PLAYER_ID = "p-99";

    @Mock
    private GameRepository gameRepository;

    private GetGameUseCase getGameUseCase;
    private Game game;

    @BeforeEach
    void setUp() {
        getGameUseCase = new GetGameUseCase(
                gameRepository,
                new GameOutputMapper()
        );

        game = new Game(
                GAME_ID,
                LOBBY_ID,
                List.of(
                        new GameParticipant(
                                "h-1",
                                "Thorin",
                                FIRST_PLAYER_ID,
                                2,
                                HitPoints.full(24)
                        ),
                        new GameParticipant(
                                "h-2",
                                "Eldrin",
                                SECOND_PLAYER_ID,
                                1,
                                HitPoints.full(10)
                        )
                )
        );
    }

    @Test
    void givenExistingGame_whenParticipantConsults_thenReturnsGameId() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.id()).isEqualTo(GAME_ID.value());
    }

    @Test
    void givenExistingGame_whenParticipantConsults_thenReturnsLobbyId() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.lobbyId()).isEqualTo(LOBBY_ID);
    }

    @Test
    void givenExistingGame_whenParticipantConsults_thenReturnsGameMode() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.mode()).isEqualTo("FREE_FOR_ALL");
    }

    @Test
    void givenGameInProgress_whenParticipantConsults_thenReturnsGameState() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.state()).isEqualTo("IN_PROGRESS");
    }

    @Test
    void givenGameInProgress_whenParticipantConsults_thenReturnsNoWinner() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.winnerHeroId()).isNull();
    }

    @Test
    void givenExistingGame_whenParticipantConsults_thenReturnsAllHeroes() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.heroes()).hasSize(2);
    }

    @Test
    void givenExistingGame_whenParticipantConsults_thenReturnsHeroProperties() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        GameParticipantOutput hero = output.heroes().getFirst();

        assertThat(hero.id()).isEqualTo("h-1");
        assertThat(hero.name()).isEqualTo("Thorin");
        assertThat(hero.playerId()).isEqualTo(FIRST_PLAYER_ID);
        assertThat(hero.level()).isEqualTo(2);
    }

    @Test
    void givenExistingGame_whenParticipantConsults_thenReturnsHitPoints() {
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        HitPointsOutput hitPoints = output.heroes()
                .getFirst()
                .hitPoints();

        assertThat(hitPoints.current()).isEqualTo(24);
        assertThat(hitPoints.max()).isEqualTo(24);
    }

    @Test
    void givenSecondParticipant_whenConsulting_thenReturnsGame() {
        prepareExistingGame();

        GameOutput output = consultAs(SECOND_PLAYER_ID);

        assertThat(output.id()).isEqualTo(GAME_ID.value());
    }

    @Test
    void givenUnknownGame_whenConsulting_thenThrowsGameNotFoundException() {
        when(gameRepository.findById(GAME_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                GameNotFoundException.class,
                () -> consultAs(FIRST_PLAYER_ID)
        );
    }

    @Test
    void givenNonParticipant_whenConsulting_thenThrowsForbiddenException() {
        prepareExistingGame();

        assertThrows(
                GameAccessForbiddenException.class,
                () -> consultAs(UNKNOWN_PLAYER_ID)
        );
    }

    @Test
    void givenExistingGame_whenConsulting_thenSearchesByGameId() {
        prepareExistingGame();

        consultAs(FIRST_PLAYER_ID);

        verify(gameRepository).findById(GAME_ID);
    }

    @Test
    void givenExistingGame_whenConsulting_thenDoesNotSaveGame() {
        prepareExistingGame();

        consultAs(FIRST_PLAYER_ID);

        verify(gameRepository, never()).save(any(Game.class));
    }

    private void prepareExistingGame() {
        when(gameRepository.findById(GAME_ID))
                .thenReturn(Optional.of(game));
    }

    private GameOutput consultAs(String playerId) {
        return getGameUseCase.execute(
                new GetGameQuery(GAME_ID.value(), playerId)
        );
    }

    @Test
    void givenFinishedGame_whenParticipantConsults_thenReturnsFinishedState() {
        game.applyDamage("h-2", 10);
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.state()).isEqualTo("FINISHED");
    }

    @Test
    void givenFinishedGame_whenParticipantConsults_thenReturnsWinner() {
        game.applyDamage("h-2", 10);
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        assertThat(output.winnerHeroId()).isEqualTo("h-1");
    }

    @Test
    void givenFinishedGame_whenLosingParticipantConsults_thenReturnsGame() {
        game.applyDamage("h-2", 10);
        prepareExistingGame();

        GameOutput output = consultAs(SECOND_PLAYER_ID);

        assertThat(output.state()).isEqualTo("FINISHED");
        assertThat(output.winnerHeroId()).isEqualTo("h-1");
    }

    @Test
    void givenFinishedGame_whenNonParticipantConsults_thenThrowsForbiddenException() {
        game.applyDamage("h-2", 10);
        prepareExistingGame();

        assertThrows(
                GameAccessForbiddenException.class,
                () -> consultAs(UNKNOWN_PLAYER_ID)
        );
    }

    @Test
    void givenInjuredHero_whenParticipantConsults_thenReturnsCurrentHitPoints() {
        game.applyDamage("h-2", 5);
        prepareExistingGame();

        GameOutput output = consultAs(FIRST_PLAYER_ID);

        HitPointsOutput hitPoints = output.heroes()
                .get(1)
                .hitPoints();

        assertThat(hitPoints.current()).isEqualTo(5);
        assertThat(hitPoints.max()).isEqualTo(10);
    }

    @Test
    void givenEliminatedParticipant_whenConsulting_thenReturnsGame() {
        game = new Game(
                GAME_ID,
                LOBBY_ID,
                List.of(
                        new GameParticipant(
                                "h-1",
                                "Thorin",
                                FIRST_PLAYER_ID,
                                2,
                                HitPoints.full(24)
                        ),
                        new GameParticipant(
                                "h-2",
                                "Eldrin",
                                SECOND_PLAYER_ID,
                                1,
                                HitPoints.full(10)
                        ),
                        new GameParticipant(
                                "h-3",
                                "Borin",
                                "p-3",
                                1,
                                HitPoints.full(12)
                        )
                )
        );

        game.applyDamage("h-2", 10);
        prepareExistingGame();

        GameOutput output = consultAs(SECOND_PLAYER_ID);

        assertThat(output.state()).isEqualTo("IN_PROGRESS");
        assertThat(output.heroes().get(1)
                .hitPoints().current()).isEqualTo(0);
    }
}

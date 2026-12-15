package epic.game.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameLifecycleTest {

    private static final String FIRST_HERO_ID = "h-1";
    private static final String SECOND_HERO_ID = "h-2";
    private static final String THIRD_HERO_ID = "h-3";

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(
                new GameId("g-1"),
                "l-1",
                List.of(
                        new GameParticipant(
                                FIRST_HERO_ID,
                                "Thorin",
                                "p-1",
                                2,
                                HitPoints.full(24)
                        ),
                        new GameParticipant(
                                SECOND_HERO_ID,
                                "Eldrin",
                                "p-2",
                                1,
                                HitPoints.full(10)
                        ),
                        new GameParticipant(
                                THIRD_HERO_ID,
                                "Borin",
                                "p-3",
                                1,
                                HitPoints.full(12)
                        )
                )
        );
    }

    @Test
    void givenGameInProgress_whenApplyingDamage_thenHeroLosesHitPoints() {
        game.applyDamage(SECOND_HERO_ID, 5);

        assertThat(findHero(SECOND_HERO_ID)
                .hitPoints().current()).isEqualTo(5);
    }

    @Test
    void givenGameInProgress_whenApplyingDamage_thenOtherHeroesAreUnchanged() {
        game.applyDamage(SECOND_HERO_ID, 5);

        assertThat(findHero(FIRST_HERO_ID)
                .hitPoints().current()).isEqualTo(24);

        assertThat(findHero(THIRD_HERO_ID)
                .hitPoints().current()).isEqualTo(12);
    }

    @Test
    void givenThreeHeroes_whenOneIsEliminated_thenGameRemainsInProgress() {
        game.applyDamage(SECOND_HERO_ID, 10);

        assertThat(game.state()).isEqualTo(GameState.IN_PROGRESS);
    }

    @Test
    void givenThreeHeroes_whenOneIsEliminated_thenHeroHasZeroHitPoints() {
        game.applyDamage(SECOND_HERO_ID, 10);

        assertThat(findHero(SECOND_HERO_ID).isEliminated()).isTrue();
    }

    @Test
    void givenTwoRemainingHeroes_whenConsultingWinner_thenWinnerIsNull() {
        game.applyDamage(SECOND_HERO_ID, 10);

        assertThat(game.winnerHeroId()).isNull();
    }

    @Test
    void givenOneRemainingHero_whenLastOpponentIsEliminated_thenGameIsFinished() {
        finishGame();

        assertThat(game.state()).isEqualTo(GameState.FINISHED);
        assertThat(game.isFinished()).isTrue();
    }

    @Test
    void givenFinishedGame_whenConsultingWinner_thenReturnsLastStandingHero() {
        finishGame();

        assertThat(game.winnerHeroId()).isEqualTo(FIRST_HERO_ID);
    }

    @Test
    void givenFinishedGame_whenConsultingHeroes_thenAllHitPointsAreRestored() {
        game.applyDamage(FIRST_HERO_ID, 6);

        finishGame();

        assertThat(findHero(FIRST_HERO_ID)
                .hitPoints().current()).isEqualTo(24);

        assertThat(findHero(SECOND_HERO_ID)
                .hitPoints().current()).isEqualTo(10);

        assertThat(findHero(THIRD_HERO_ID)
                .hitPoints().current()).isEqualTo(12);
    }

    @Test
    void givenFinishedGame_whenConsultingHeroes_thenLevelsArePreserved() {
        finishGame();

        assertThat(findHero(FIRST_HERO_ID).level()).isEqualTo(2);
        assertThat(findHero(SECOND_HERO_ID).level()).isEqualTo(1);
        assertThat(findHero(THIRD_HERO_ID).level()).isEqualTo(1);
    }

    @Test
    void givenFinishedGame_whenConsultingParticipants_thenAllRemainInGame() {
        finishGame();

        assertThat(game.participants()).hasSize(3);
    }

    @Test
    void givenFinishedGame_whenApplyingDamage_thenThrowsException() {
        finishGame();

        assertThrows(
                IllegalStateException.class,
                () -> game.applyDamage(FIRST_HERO_ID, 5)
        );
    }

    @Test
    void givenEliminatedHero_whenApplyingDamage_thenThrowsException() {
        game.applyDamage(SECOND_HERO_ID, 10);

        assertThrows(
                IllegalStateException.class,
                () -> game.applyDamage(SECOND_HERO_ID, 5)
        );
    }

    @Test
    void givenUnknownHero_whenApplyingDamage_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> game.applyDamage("h-99", 5)
        );
    }

    @Test
    void givenNegativeDamage_whenApplyingDamage_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> game.applyDamage(FIRST_HERO_ID, -5)
        );
    }

    @Test
    void givenNegativeDamage_whenRejected_thenHitPointsRemainUnchanged() {
        assertThrows(
                IllegalArgumentException.class,
                () -> game.applyDamage(FIRST_HERO_ID, -5)
        );

        assertThat(findHero(FIRST_HERO_ID)
                .hitPoints().current()).isEqualTo(24);
    }

    @Test
    void givenParticipantsSnapshot_whenApplyingDamage_thenSnapshotRemainsUnchanged() {
        List<GameParticipant> snapshot = game.participants();

        game.applyDamage(FIRST_HERO_ID, 5);

        assertThat(snapshot.getFirst()
                .hitPoints().current()).isEqualTo(24);

        assertThat(findHero(FIRST_HERO_ID)
                .hitPoints().current()).isEqualTo(19);
    }

    private void finishGame() {
        game.applyDamage(SECOND_HERO_ID, 10);
        game.applyDamage(THIRD_HERO_ID, 12);
    }

    private GameParticipant findHero(String heroId) {
        return game.participants().stream()
                .filter(hero -> hero.heroId().equals(heroId))
                .findFirst()
                .orElseThrow();
    }
}

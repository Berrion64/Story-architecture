package epic.game.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameParticipantTest {

    @Test
    void givenValidValues_whenCreatingParticipant_thenStoresValues() {
        GameParticipant participant = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        assertThat(participant.heroId()).isEqualTo("h-1");
        assertThat(participant.name()).isEqualTo("Thorin");
        assertThat(participant.playerId()).isEqualTo("p-1");
        assertThat(participant.level()).isEqualTo(2);
        assertThat(participant.hitPoints())
                .isEqualTo(HitPoints.full(24));
    }

    @Test
    void givenEmptyHeroId_whenCreatingParticipant_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameParticipant(
                        "", "Thorin", "p-1", 2,
                        HitPoints.full(24)
                )
        );
    }

    @Test
    void givenEmptyName_whenCreatingParticipant_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameParticipant(
                        "h-1", "", "p-1", 2,
                        HitPoints.full(24)
                )
        );
    }

    @Test
    void givenEmptyPlayerId_whenCreatingParticipant_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameParticipant(
                        "h-1", "Thorin", "", 2,
                        HitPoints.full(24)
                )
        );
    }

    @Test
    void givenInvalidLevel_whenCreatingParticipant_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameParticipant(
                        "h-1", "Thorin", "p-1", 0,
                        HitPoints.full(24)
                )
        );
    }

    @Test
    void givenNullHitPoints_whenCreatingParticipant_thenThrowsException() {
        assertThrows(
                NullPointerException.class,
                () -> new GameParticipant(
                        "h-1", "Thorin", "p-1", 2, null
                )
        );
    }

    @Test
    void givenZeroHitPoints_whenCheckingElimination_thenReturnsTrue() {
        GameParticipant participant = new GameParticipant(
                "h-1", "Thorin", "p-1", 2,
                new HitPoints(0, 24)
        );

        assertThat(participant.isEliminated()).isTrue();
    }

    @Test
    void givenPositiveHitPoints_whenCheckingElimination_thenReturnsFalse() {
        GameParticipant participant = new GameParticipant(
                "h-1", "Thorin", "p-1", 2,
                new HitPoints(10, 24)
        );

        assertThat(participant.isEliminated()).isFalse();
    }

    @Test
    void givenReducedHitPoints_whenRestoring_thenReturnsRestoredParticipant() {
        GameParticipant participant = new GameParticipant(
                "h-1", "Thorin", "p-1", 2,
                new HitPoints(5, 24)
        );

        GameParticipant restored = participant.restoreHitPoints();

        assertThat(restored).isEqualTo(
                new GameParticipant(
                        "h-1", "Thorin", "p-1", 2,
                        HitPoints.full(24)
                )
        );

        assertThat(participant.hitPoints().current()).isEqualTo(5);
    }

    @Test
    void givenParticipant_whenTakingDamage_thenLosesHitPoints() {
        GameParticipant hero = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        GameParticipant result = hero.takeDamage(5);

        assertThat(result.hitPoints().current()).isEqualTo(19);
    }

    @Test
    void givenParticipant_whenTakingLethalDamage_thenIsEliminated() {
        GameParticipant hero = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        GameParticipant result = hero.takeDamage(24);

        assertThat(result.isEliminated()).isTrue();
    }

    @Test
    void givenParticipant_whenTakingDamage_thenPreservesIdentityAndLevel() {
        GameParticipant hero = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        GameParticipant result = hero.takeDamage(5);

        assertThat(result.heroId()).isEqualTo("h-1");
        assertThat(result.name()).isEqualTo("Thorin");
        assertThat(result.playerId()).isEqualTo("p-1");
        assertThat(result.level()).isEqualTo(2);
    }

    @Test
    void givenParticipant_whenTakingDamage_thenOriginalRemainsUnchanged() {
        GameParticipant hero = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                HitPoints.full(24)
        );

        hero.takeDamage(5);

        assertThat(hero.hitPoints().current()).isEqualTo(24);
    }
}

package epic.game.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HitPointsTest {

    @Test
    void givenValidValues_whenCreatingHitPoints_thenStoresValues() {
        HitPoints hitPoints = new HitPoints(15, 24);

        assertThat(hitPoints.current()).isEqualTo(15);
        assertThat(hitPoints.max()).isEqualTo(24);
    }

    @Test
    void givenMaximum_whenCreatingFullHitPoints_thenCurrentEqualsMaximum() {
        HitPoints hitPoints = HitPoints.full(24);

        assertThat(hitPoints.current()).isEqualTo(24);
        assertThat(hitPoints.max()).isEqualTo(24);
    }

    @Test
    void givenInvalidMaximum_whenCreatingHitPoints_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new HitPoints(0, 0)
        );
    }

    @Test
    void givenNegativeCurrent_whenCreatingHitPoints_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new HitPoints(-1, 24)
        );
    }

    @Test
    void givenCurrentAboveMaximum_whenCreatingHitPoints_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new HitPoints(25, 24)
        );
    }

    @Test
    void givenZeroHitPoints_whenCheckingElimination_thenReturnsTrue() {
        HitPoints hitPoints = new HitPoints(0, 24);

        assertThat(hitPoints.isEliminated()).isTrue();
    }

    @Test
    void givenPositiveHitPoints_whenCheckingElimination_thenReturnsFalse() {
        HitPoints hitPoints = new HitPoints(10, 24);

        assertThat(hitPoints.isEliminated()).isFalse();
    }

    @Test
    void givenReducedHitPoints_whenRestoring_thenReturnsFullHitPoints() {
        HitPoints hitPoints = new HitPoints(5, 24);

        HitPoints restored = hitPoints.restore();

        assertThat(restored).isEqualTo(new HitPoints(24, 24));
        assertThat(hitPoints.current()).isEqualTo(5);
    }

    @Test
    void givenFullHitPoints_whenTakingDamage_thenReducesCurrentHitPoints() {
        HitPoints hitPoints = HitPoints.full(24);

        HitPoints result = hitPoints.takeDamage(5);

        assertThat(result.current()).isEqualTo(19);
    }

    @Test
    void givenHitPoints_whenTakingDamage_thenMaximumRemainsUnchanged() {
        HitPoints hitPoints = HitPoints.full(24);

        HitPoints result = hitPoints.takeDamage(5);

        assertThat(result.max()).isEqualTo(24);
    }

    @Test
    void givenHitPoints_whenTakingExcessiveDamage_thenCurrentIsZero() {
        HitPoints hitPoints = HitPoints.full(24);

        HitPoints result = hitPoints.takeDamage(30);

        assertThat(result.current()).isEqualTo(0);
    }

    @Test
    void givenHitPoints_whenTakingZeroDamage_thenRemainsUnchanged() {
        HitPoints hitPoints = HitPoints.full(24);

        HitPoints result = hitPoints.takeDamage(0);

        assertThat(result).isEqualTo(hitPoints);
    }

    @Test
    void givenHitPoints_whenTakingNegativeDamage_thenThrowsException() {
        HitPoints hitPoints = HitPoints.full(24);

        assertThrows(
                IllegalArgumentException.class,
                () -> hitPoints.takeDamage(-5)
        );
    }

    @Test
    void givenHitPoints_whenTakingDamage_thenOriginalRemainsUnchanged() {
        HitPoints hitPoints = HitPoints.full(24);

        hitPoints.takeDamage(5);

        assertThat(hitPoints.current()).isEqualTo(24);
    }
}

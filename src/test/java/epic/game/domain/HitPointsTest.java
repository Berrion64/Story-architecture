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
}

package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HitPointsFixture.MAX;
import static epic.hero.domain.fixtures.HitPointsFixture.MINIMUM_MAX;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HitPointsTest {

    @Test
    void hitPoints_currentAboveMax_isRefused() {
        int aboveMax = MAX + 1;

        assertThrows(InvalidHitPointsException.class, () -> new HitPoints(aboveMax, MAX));
    }

    @Test
    void hitPoints_currentAtMax_isAccepted() {
        HitPoints hitPoints = new HitPoints(MAX, MAX);

        assertThat(hitPoints.current()).isEqualTo(MAX);
    }

    @Test
    void hitPoints_negativeCurrent_isRefused() {
        assertThrows(InvalidHitPointsException.class, () -> new HitPoints(-1, MAX));
    }

    @Test
    void hitPoints_currentAtZero_isAccepted() {
        HitPoints hitPoints = new HitPoints(0, MAX);

        assertThat(hitPoints.current()).isEqualTo(0);
    }

    @Test
    void hitPoints_maxBelowMinimum_isRefused() {
        int belowMinimum = MINIMUM_MAX - 1;

        assertThrows(InvalidHitPointsException.class, () -> new HitPoints(0, belowMinimum));
    }

    @Test
    void hitPoints_maxAtMinimum_isAccepted() {
        HitPoints hitPoints = new HitPoints(MINIMUM_MAX, MINIMUM_MAX);

        assertThat(hitPoints.max()).isEqualTo(MINIMUM_MAX);
    }

    @Test
    void atFirstLevel_addsTheConstitutionModifierToTheBase() {
        HitPoints hitPoints = HitPoints.atFirstLevel(12, 3);

        assertThat(hitPoints.max()).isEqualTo(15);
    }

    @Test
    void atFirstLevel_negativeModifier_lowersTheMaximum() {
        HitPoints hitPoints = HitPoints.atFirstLevel(12, -1);

        assertThat(hitPoints.max()).isEqualTo(11);
    }

    @Test
    void atFirstLevel_startsAtFullHealth() {
        HitPoints hitPoints = HitPoints.atFirstLevel(10, 2);

        assertThat(hitPoints.current()).isEqualTo(hitPoints.max());
    }

    @ParameterizedTest
    @CsvSource({"12,-10,2", "12,-11,1", "12,-12,1", "12,-20,1"})
    void atFirstLevel_neverGoesBelowOne(int base, int modifier, int expectedMax) {
        HitPoints hitPoints = HitPoints.atFirstLevel(base, modifier);

        assertThat(hitPoints.max()).isEqualTo(expectedMax);
    }
}

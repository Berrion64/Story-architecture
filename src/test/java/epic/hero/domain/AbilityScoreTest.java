package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AbilityScoreTest {
    private static final int MINIMUM = 1;
    private static final int MAXIMUM = 20;

    @Test
    void score_belowMinimum_isRefused() {
        int belowMinimum = MINIMUM - 1;

        assertThrows(InvalidAbilityScoreException.class, () -> new AbilityScore(belowMinimum));
    }

    @Test
    void score_atMinimum_isAccepted() {
        AbilityScore score = new AbilityScore(MINIMUM);

        assertThat(score.value()).isEqualTo(MINIMUM);
    }

    @Test
    void score_aboveMaximum_isRefused() {
        int aboveMaximum = MAXIMUM + 1;

        assertThrows(InvalidAbilityScoreException.class, () -> new AbilityScore(aboveMaximum));
    }

    @Test
    void score_atMaximum_isAccepted() {
        AbilityScore score = new AbilityScore(MAXIMUM);

        assertThat(score.value()).isEqualTo(MAXIMUM);
    }

    @ParameterizedTest
    @CsvSource({"1,-5", "2,-4", "3,-4", "8,-1", "9,-1", "10,0", "11,0", "12,1", "15,2", "16,3", "20,5"})
    void modifier_isHalfTheDistanceToTenRoundedDown(int value, int expectedModifier) {
        AbilityScore score = new AbilityScore(value);

        assertThat(score.modifier()).isEqualTo(expectedModifier);
    }

    @Test
    void increasedBy_belowTheMaximum_addsTheBonus() {
        AbilityScore score = new AbilityScore(15);

        AbilityScore increased = score.increasedBy(2);

        assertThat(increased.value()).isEqualTo(17);
    }

    @Test
    void increasedBy_reachingExactlyTheMaximum_isAccepted() {
        AbilityScore score = new AbilityScore(MAXIMUM - 2);

        AbilityScore increased = score.increasedBy(2);

        assertThat(increased.value()).isEqualTo(MAXIMUM);
    }

    @Test
    void increasedBy_pastTheMaximum_isCappedAtTheMaximum() {
        AbilityScore score = new AbilityScore(MAXIMUM - 1);

        AbilityScore increased = score.increasedBy(5);

        assertThat(increased.value()).isEqualTo(MAXIMUM);
    }

    @Test
    void increasedBy_negativeBonus_lowersTheScore() {
        AbilityScore score = new AbilityScore(3);

        AbilityScore decreased = score.increasedBy(-1);

        assertThat(decreased.value()).isEqualTo(2);
    }
}

package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.ChosenAbilitiesBuilder.aChosenAbilities;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHOSEN_MAXIMUM;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHOSEN_MINIMUM;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CONSTITUTION;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.STRENGTH;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class AbilityScoresTest {

    @ParameterizedTest
    @EnumSource(Ability.class)
    void chosen_belowMinimum_isRefused(Ability ability) {
        ChosenAbilities chosen = aChosenAbilities().with(ability, CHOSEN_MINIMUM - 1).build();

        assertThrows(InvalidAbilityScoreException.class, () -> AbilityScores.chosen(chosen));
    }

    @ParameterizedTest
    @EnumSource(Ability.class)
    void chosen_atMinimum_isAccepted(Ability ability) {
        ChosenAbilities chosen = aChosenAbilities().with(ability, CHOSEN_MINIMUM).build();

        AbilityScores scores = AbilityScores.chosen(chosen);

        assertThat(scores.scoreOf(ability).value()).isEqualTo(CHOSEN_MINIMUM);
    }

    @ParameterizedTest
    @EnumSource(Ability.class)
    void chosen_aboveMaximum_isRefused(Ability ability) {
        ChosenAbilities chosen = aChosenAbilities().with(ability, CHOSEN_MAXIMUM + 1).build();

        assertThrows(InvalidAbilityScoreException.class, () -> AbilityScores.chosen(chosen));
    }

    @ParameterizedTest
    @EnumSource(Ability.class)
    void chosen_atMaximum_isAccepted(Ability ability) {
        ChosenAbilities chosen = aChosenAbilities().with(ability, CHOSEN_MAXIMUM).build();

        AbilityScores scores = AbilityScores.chosen(chosen);

        assertThat(scores.scoreOf(ability).value()).isEqualTo(CHOSEN_MAXIMUM);
    }

    @Test
    void chosen_outOfRange_namesTheFaultyAbility() {
        ChosenAbilities chosen = aChosenAbilities().with(Ability.WISDOM, CHOSEN_MAXIMUM + 1).build();

        InvalidAbilityScoreException exception =
                assertThrows(InvalidAbilityScoreException.class, () -> AbilityScores.chosen(chosen));

        assertThat(exception).hasMessageThat().contains("WISDOM");
    }

    @Test
    void chosen_keepsTheScoreOfEachAbility() {
        AbilityScores scores = AbilityScores.chosen(aChosenAbilities().build());

        assertThat(scores.scoreOf(Ability.STRENGTH).value()).isEqualTo(STRENGTH);
        assertThat(scores.scoreOf(Ability.CONSTITUTION).value()).isEqualTo(CONSTITUTION);
    }

    @Test
    void modifierOf_usesTheScoreOfTheAbility() {
        AbilityScores scores = AbilityScores.chosen(aChosenAbilities().with(Ability.STRENGTH, 16).build());

        assertThat(scores.modifierOf(Ability.STRENGTH)).isEqualTo(3);
    }

    @Test
    void increasedBy_changesOnlyTheTargetedAbility() {
        AbilityScores scores = AbilityScores.chosen(aChosenAbilities().build());

        AbilityScores increased = scores.increasedBy(Ability.STRENGTH, 1);

        assertThat(increased.scoreOf(Ability.STRENGTH).value()).isEqualTo(STRENGTH + 1);
        assertThat(increased.scoreOf(Ability.CONSTITUTION).value()).isEqualTo(CONSTITUTION);
    }

    @Test
    void increasedBy_leavesTheOriginalScoresUntouched() {
        AbilityScores scores = AbilityScores.chosen(aChosenAbilities().build());

        scores.increasedBy(Ability.STRENGTH, 1);

        assertThat(scores.scoreOf(Ability.STRENGTH).value()).isEqualTo(STRENGTH);
    }

    @Test
    void scores_withTheSameValues_areEqual() {
        AbilityScores first = AbilityScores.chosen(aChosenAbilities().build());
        AbilityScores second = AbilityScores.chosen(aChosenAbilities().build());

        assertThat(first).isEqualTo(second);
    }
}

package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.ChosenAbilitiesBuilder.aChosenAbilities;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.AVERAGE;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHOSEN_MAXIMUM;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHOSEN_MINIMUM;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.averageChosenAbilities;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class SpeciesTest {

    @ParameterizedTest
    @EnumSource(Ability.class)
    void human_addsOneToEveryAbility(Ability ability) {
        AbilityScores scores = Species.HUMAN.applyBonusesTo(AbilityScores.chosen(averageChosenAbilities()));

        assertThat(scores.scoreOf(ability).value()).isEqualTo(AVERAGE + 1);
    }

    @Test
    void elf_addsTwoDexterityAndOneIntelligence() {
        AbilityScores scores = Species.ELF.applyBonusesTo(AbilityScores.chosen(averageChosenAbilities()));

        assertThat(scores.scoreOf(Ability.DEXTERITY).value()).isEqualTo(AVERAGE + 2);
        assertThat(scores.scoreOf(Ability.INTELLIGENCE).value()).isEqualTo(AVERAGE + 1);
    }

    @Test
    void elf_leavesTheOtherAbilitiesUnchanged() {
        AbilityScores scores = Species.ELF.applyBonusesTo(AbilityScores.chosen(averageChosenAbilities()));

        assertThat(scores.scoreOf(Ability.STRENGTH).value()).isEqualTo(AVERAGE);
        assertThat(scores.scoreOf(Ability.CONSTITUTION).value()).isEqualTo(AVERAGE);
        assertThat(scores.scoreOf(Ability.WISDOM).value()).isEqualTo(AVERAGE);
        assertThat(scores.scoreOf(Ability.CHARISMA).value()).isEqualTo(AVERAGE);
    }

    @Test
    void dwarf_addsTwoConstitutionAndOneStrength() {
        AbilityScores scores = Species.DWARF.applyBonusesTo(AbilityScores.chosen(averageChosenAbilities()));

        assertThat(scores.scoreOf(Ability.CONSTITUTION).value()).isEqualTo(AVERAGE + 2);
        assertThat(scores.scoreOf(Ability.STRENGTH).value()).isEqualTo(AVERAGE + 1);
    }

    @Test
    void dwarf_leavesTheOtherAbilitiesUnchanged() {
        AbilityScores scores = Species.DWARF.applyBonusesTo(AbilityScores.chosen(averageChosenAbilities()));

        assertThat(scores.scoreOf(Ability.DEXTERITY).value()).isEqualTo(AVERAGE);
        assertThat(scores.scoreOf(Ability.INTELLIGENCE).value()).isEqualTo(AVERAGE);
        assertThat(scores.scoreOf(Ability.WISDOM).value()).isEqualTo(AVERAGE);
        assertThat(scores.scoreOf(Ability.CHARISMA).value()).isEqualTo(AVERAGE);
    }

    @Test
    void orc_addsTwoStrengthAndOneConstitutionAndRemovesOneIntelligence() {
        AbilityScores scores = Species.ORC.applyBonusesTo(AbilityScores.chosen(averageChosenAbilities()));

        assertThat(scores.scoreOf(Ability.STRENGTH).value()).isEqualTo(AVERAGE + 2);
        assertThat(scores.scoreOf(Ability.CONSTITUTION).value()).isEqualTo(AVERAGE + 1);
        assertThat(scores.scoreOf(Ability.INTELLIGENCE).value()).isEqualTo(AVERAGE - 1);
    }

    @Test
    void orc_withIntelligenceAtChosenMinimum_dropsBelowTheChosenMinimum() {
        ChosenAbilities chosen = aChosenAbilities().with(Ability.INTELLIGENCE, CHOSEN_MINIMUM).build();

        AbilityScores scores = Species.ORC.applyBonusesTo(AbilityScores.chosen(chosen));

        assertThat(scores.scoreOf(Ability.INTELLIGENCE).value()).isEqualTo(CHOSEN_MINIMUM - 1);
    }

    @Test
    void elf_withDexterityAtChosenMaximum_reachesTheCapOfTwenty() {
        ChosenAbilities chosen = aChosenAbilities().with(Ability.DEXTERITY, CHOSEN_MAXIMUM).build();

        AbilityScores scores = Species.ELF.applyBonusesTo(AbilityScores.chosen(chosen));

        assertThat(scores.scoreOf(Ability.DEXTERITY).value()).isEqualTo(AbilityScore.MAXIMUM);
    }

    @ParameterizedTest
    @EnumSource(Species.class)
    void fromName_knownName_returnsTheSpecies(Species species) {
        Species found = Species.fromName(species.name());

        assertThat(found).isEqualTo(species);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "GOBLIN", "human", "Human", "ELF "})
    void fromName_unknownName_isRefused(String unknown) {
        assertThrows(UnknownOptionException.class, () -> Species.fromName(unknown));
    }

    @Test
    void fromName_unknownName_listsTheAllowedValues() {
        UnknownOptionException exception =
                assertThrows(UnknownOptionException.class, () -> Species.fromName("GOBLIN"));

        assertThat(exception).hasMessageThat().contains("GOBLIN");
        assertThat(exception).hasMessageThat().contains("HUMAN, ELF, DWARF, ORC");
    }
}

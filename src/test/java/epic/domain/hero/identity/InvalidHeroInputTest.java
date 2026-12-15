package epic.domain.hero.identity;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.ability.InvalidAbilityScoreException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.google.common.truth.Truth.assertThat;

class InvalidHeroInputTest {

    @ParameterizedTest
    @ValueSource(strings = {"Mage123", "Thorin!", " Thorin", "Thorin ", "T", "AbcdefghijAbcdefghijAbcdefghijA"})
    void givenInvalidName_whenCreatingHeroName_thenThrowsInvalidHeroNameException(String name) {
        Assertions.assertThrows(InvalidHeroNameException.class, () -> new HeroName(name));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Thorin", "Jean Pierre", "Éowyn", "Ab"})
    void givenValidName_whenCreatingHeroName_thenKeepsIt(String name) {
        assertThat(new HeroName(name).value()).isEqualTo(name);
    }

    @Test
    void givenNullName_whenCreatingHeroName_thenThrowsInvalidHeroNameException() {
        Assertions.assertThrows(InvalidHeroNameException.class, () -> new HeroName(null));
    }

    @Test
    void givenInvalidHeroName_whenCatchingAsIllegalArgument_thenStillCompatible() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new HeroName("Mage123"));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 19, 0, -1})
    void givenScoreOutsideThreeToEighteen_whenCreatingBaseAbilities_thenThrowsInvalidAbilityScoreException(int score) {
        Assertions.assertThrows(InvalidAbilityScoreException.class,
                () -> new BaseAbilities(score, 10, 10, 10, 10, 10));
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 10, 18})
    void givenScoreBetweenThreeAndEighteen_whenCreatingBaseAbilities_thenAccepted(int score) {
        assertThat(new BaseAbilities(score, 10, 10, 10, 10, 10).score(epic.domain.hero.ability.Ability.STRENGTH))
                .isEqualTo(score);
    }
}

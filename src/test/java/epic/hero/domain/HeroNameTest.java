package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroNameFixture.MAXIMUM_LENGTH;
import static epic.hero.domain.fixtures.HeroNameFixture.MINIMUM_LENGTH;
import static epic.hero.domain.fixtures.HeroNameFixture.nameOfLength;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class HeroNameTest {

    @Test
    void name_belowMinimumLength_isRefused() {
        String belowMinimum = nameOfLength(MINIMUM_LENGTH - 1);

        assertThrows(InvalidHeroNameException.class, () -> new HeroName(belowMinimum));
    }

    @Test
    void name_atMinimumLength_isAccepted() {
        HeroName name = new HeroName(nameOfLength(MINIMUM_LENGTH));

        assertThat(name.value().length()).isEqualTo(MINIMUM_LENGTH);
    }

    @Test
    void name_aboveMaximumLength_isRefused() {
        String aboveMaximum = nameOfLength(MAXIMUM_LENGTH + 1);

        assertThrows(InvalidHeroNameException.class, () -> new HeroName(aboveMaximum));
    }

    @Test
    void name_atMaximumLength_isAccepted() {
        HeroName name = new HeroName(nameOfLength(MAXIMUM_LENGTH));

        assertThat(name.value().length()).isEqualTo(MAXIMUM_LENGTH);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void name_blank_isRefused(String blank) {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName(blank));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Thorin2", "Thor-in", "Thor_in", "Thorin!", "R2D2"})
    void name_withDigitsOrSymbols_isRefused(String name) {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName(name));
    }

    @ParameterizedTest
    @ValueSource(strings = {" Thorin", "Thorin ", " Thorin "})
    void name_withLeadingOrTrailingSpace_isRefused(String name) {
        assertThrows(InvalidHeroNameException.class, () -> new HeroName(name));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Élodie Dupré", "Zoë", "Ægir Þór", "Thorin Fils de Thrain"})
    void name_withAccentsAndInnerSpaces_isAccepted(String name) {
        HeroName heroName = new HeroName(name);

        assertThat(heroName.value()).isEqualTo(name);
    }

    @Test
    void name_withDecomposedAccent_isCountedAsOneCharacter() {
        String decomposedSingleLetter = "É";

        assertThrows(InvalidHeroNameException.class, () -> new HeroName(decomposedSingleLetter));
    }

    @Test
    void name_withDecomposedAccent_equalsTheComposedName() {
        HeroName decomposed = new HeroName("Rémi");
        HeroName composed = new HeroName("Rémi");

        assertThat(decomposed).isEqualTo(composed);
    }

    @Test
    void isSameAs_differentCase_isTrue() {
        HeroName upper = new HeroName("THORIN");
        HeroName lower = new HeroName("thorin");

        assertThat(upper.isSameAs(lower)).isTrue();
    }

    @Test
    void isSameAs_differentCaseOnAccents_isTrue() {
        HeroName upper = new HeroName("Élodie");
        HeroName lower = new HeroName("élodie");

        assertThat(upper.isSameAs(lower)).isTrue();
    }

    @Test
    void isSameAs_differentName_isFalse() {
        HeroName thorin = new HeroName("Thorin");
        HeroName lyra = new HeroName("Lyra");

        assertThat(thorin.isSameAs(lyra)).isFalse();
    }
}

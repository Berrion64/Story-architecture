package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroIdFixture.HERO_ID;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class HeroIdTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void heroId_blank_isRefused(String blank) {
        assertThrows(InvalidIdentifierException.class, () -> new HeroId(blank));
    }

    @Test
    void heroId_withAValue_isAccepted() {
        HeroId heroId = new HeroId(HERO_ID);

        assertThat(heroId.value()).isEqualTo(HERO_ID);
    }

    @Test
    void toString_isTheValue() {
        assertThat(new HeroId(HERO_ID).toString()).isEqualTo(HERO_ID);
    }
}

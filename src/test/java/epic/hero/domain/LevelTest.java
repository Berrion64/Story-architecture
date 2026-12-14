package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LevelTest {
    private static final int FIRST_LEVEL = 1;

    @Test
    void level_belowFirst_isRefused() {
        int belowFirst = FIRST_LEVEL - 1;

        assertThrows(InvalidLevelException.class, () -> new Level(belowFirst));
    }

    @Test
    void level_atFirst_isAccepted() {
        Level level = new Level(FIRST_LEVEL);

        assertThat(level.value()).isEqualTo(FIRST_LEVEL);
    }

    @Test
    void first_isLevelOne() {
        assertThat(Level.first().value()).isEqualTo(FIRST_LEVEL);
    }
}

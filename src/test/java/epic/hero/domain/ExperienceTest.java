package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ExperienceTest {
    private static final int NO_EXPERIENCE = 0;

    @Test
    void experience_belowZero_isRefused() {
        int belowZero = NO_EXPERIENCE - 1;

        assertThrows(InvalidExperienceException.class, () -> new Experience(belowZero));
    }

    @Test
    void experience_atZero_isAccepted() {
        Experience experience = new Experience(NO_EXPERIENCE);

        assertThat(experience.value()).isEqualTo(NO_EXPERIENCE);
    }

    @Test
    void none_isZero() {
        assertThat(Experience.none().value()).isEqualTo(NO_EXPERIENCE);
    }
}

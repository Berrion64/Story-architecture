package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.PlayerIdFixture.PLAYER_ID;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class PlayerIdTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void playerId_blank_isRefused(String blank) {
        assertThrows(InvalidIdentifierException.class, () -> new PlayerId(blank));
    }

    @Test
    void playerId_withAValue_isAccepted() {
        PlayerId playerId = new PlayerId(PLAYER_ID);

        assertThat(playerId.value()).isEqualTo(PLAYER_ID);
    }

    @Test
    void toString_isTheValue() {
        assertThat(new PlayerId(PLAYER_ID).toString()).isEqualTo(PLAYER_ID);
    }
}

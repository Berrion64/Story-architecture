package epic.game.domain;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameIdTest {

    @Test
    void givenValidId_whenCreatingGameId_thenStoresValue() {
        GameId id = new GameId("g-1");

        assertThat(id.value()).isEqualTo("g-1");
    }

    @Test
    void givenNullId_whenCreatingGameId_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameId(null)
        );
    }

    @Test
    void givenEmptyId_whenCreatingGameId_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameId("")
        );
    }

    @Test
    void givenBlankId_whenCreatingGameId_thenThrowsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameId("   ")
        );
    }

    @Test
    void givenSameValues_whenComparingGameIds_thenAreEqual() {
        GameId first = new GameId("g-1");
        GameId second = new GameId("g-1");

        assertThat(first).isEqualTo(second);
    }
}

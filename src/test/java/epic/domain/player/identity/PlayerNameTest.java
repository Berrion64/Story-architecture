package epic.domain.player.identity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PlayerNameTest {
    @Test void shouldAcceptValidName() { assertEquals("Arthur", new PlayerName("Arthur").value()); }
    @Test void shouldRejectEmptyName() { assertThrows(IllegalArgumentException.class, () -> new PlayerName("")); }
    @Test void shouldRejectBlankName() { assertThrows(IllegalArgumentException.class, () -> new PlayerName("   ")); }
    @Test void shouldRejectNullName() { assertThrows(IllegalArgumentException.class, () -> new PlayerName(null)); }
}

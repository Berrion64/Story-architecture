package epic.domain.player.identity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class PlayerIdTest {
    @Test void shouldGenerateUniqueIdentifiers() { assertNotEquals(PlayerId.generate(), PlayerId.generate()); }
    @Test void shouldRecreateIdentifierFromString() { PlayerId id = PlayerId.generate(); assertEquals(id, PlayerId.from(id.toString())); }
    @Test void shouldRejectNullIdentifier() { assertThrows(NullPointerException.class, () -> new PlayerId(null)); }
    @Test void shouldRejectInvalidIdentifier() { assertThrows(IllegalArgumentException.class, () -> PlayerId.from("invalid-id")); }
}

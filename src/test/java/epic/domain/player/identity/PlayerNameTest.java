package epic.domain.player.identity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerNameTest {
    @Test
    void shouldAcceptValidName() {
        System.out.println("[PlayerNameTest#shouldAcceptValidName] 1. Validation du nom 'Arthur'");
        assertEquals("Arthur", new PlayerName("Arthur").value());
        System.out.println("[PlayerNameTest#shouldAcceptValidName]    -> OK: nom 'Arthur' accepte");
    }

    @Test
    void shouldRejectEmptyName() {
        System.out.println("[PlayerNameTest#shouldRejectEmptyName] 1. Rejet d'un nom vide (\"\")");
        assertThrows(IllegalArgumentException.class, () -> new PlayerName(""));
        System.out.println("[PlayerNameTest#shouldRejectEmptyName]    -> OK: IllegalArgumentException levee");
    }

    @Test
    void shouldRejectBlankName() {
        System.out.println("[PlayerNameTest#shouldRejectBlankName] 1. Rejet d'un nom compose d'espaces (\"   \")");
        assertThrows(IllegalArgumentException.class, () -> new PlayerName("   "));
        System.out.println("[PlayerNameTest#shouldRejectBlankName]    -> OK: IllegalArgumentException levee");
    }

    @Test
    void shouldRejectNullName() {
        System.out.println("[PlayerNameTest#shouldRejectNullName] 1. Rejet d'un nom null");
        assertThrows(IllegalArgumentException.class, () -> new PlayerName(null));
        System.out.println("[PlayerNameTest#shouldRejectNullName]    -> OK: IllegalArgumentException levee");
    }
}

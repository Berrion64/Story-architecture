package epic.domain.player.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RawPasswordTest {
    @Test
    void shouldAcceptValidPasswordAndHideToString() {
        System.out.println("[RawPasswordTest#shouldAcceptValidPassword] 1. Validation d'un mot de passe de 8+ caracteres");
        RawPassword password = new RawPassword("dragon-2026");
        assertEquals("dragon-2026", password.value());
        assertEquals("[PROTECTED]", password.toString());
        System.out.println("[RawPasswordTest#shouldAcceptValidPassword]    -> OK: mot de passe accepte et masque dans toString()");
    }

    @Test
    void shouldRejectMissingPassword() {
        System.out.println("[RawPasswordTest#shouldRejectMissingPassword] 1. Rejet d'un mot de passe null ou vide");
        assertThrows(IllegalArgumentException.class, () -> new RawPassword(null));
        assertThrows(IllegalArgumentException.class, () -> new RawPassword(""));
        System.out.println("[RawPasswordTest#shouldRejectMissingPassword]    -> OK: IllegalArgumentException levee");
    }

    @Test
    void shouldRejectShortPassword() {
        System.out.println("[RawPasswordTest#shouldRejectShortPassword] 1. Rejet d'un mot de passe < 8 caracteres");
        assertThrows(PasswordTooShortException.class, () -> new RawPassword("abc1234"));
        System.out.println("[RawPasswordTest#shouldRejectShortPassword]    -> OK: PasswordTooShortException levee");
    }
}

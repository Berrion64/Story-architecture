package epic.domain.player.identity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PseudonymTest {
    @Test
    void shouldAcceptValidPseudonym() {
        System.out.println("[PseudonymTest#shouldAcceptValidPseudonym] 1. Validation du pseudonyme 'Aria_01'");
        Pseudonym pseudonym = new Pseudonym("Aria_01");
        assertEquals("Aria_01", pseudonym.value());
        assertEquals("aria_01", pseudonym.uniquenessKey());
        System.out.println("[PseudonymTest#shouldAcceptValidPseudonym]    -> OK: pseudonyme valide, cle = " + pseudonym.uniquenessKey());
    }

    @Test
    void shouldRejectInvalidPseudonyms() {
        System.out.println("[PseudonymTest#shouldRejectInvalidPseudonyms] 1. Rejet des pseudonymes invalides");
        for (String invalid : new String[]{null, "", "Ab", "a".repeat(21), "Aria 1", "Aria-1", "Aria!"}) {
            assertThrows(IllegalArgumentException.class, () -> new Pseudonym(invalid));
            System.out.println("[PseudonymTest#shouldRejectInvalidPseudonyms]    -> OK: rejete '" + invalid + "'");
        }
    }
}

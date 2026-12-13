package epic.domain.hero.ability;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BaseAbilitiesTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[BaseAbilitiesTest] 1. Verification d'un score de Force valide (18)");
        assertEquals(18, new BaseAbilities(18, 3, 3, 3, 3, 3).score(Ability.STRENGTH));
        System.out.println("[BaseAbilitiesTest]    -> OK: STRENGTH = 18 accepte");

        System.out.println("[BaseAbilitiesTest] 2. Rejet d'un score inferieur a 3 (2)");
        assertThrows(IllegalArgumentException.class, () -> new BaseAbilities(2, 3, 3, 3, 3, 3));
        System.out.println("[BaseAbilitiesTest]    -> OK: IllegalArgumentException levee pour score = 2");

        System.out.println("[BaseAbilitiesTest] 3. Rejet d'un score superieur a 18 (19)");
        assertThrows(IllegalArgumentException.class, () -> new BaseAbilities(19, 3, 3, 3, 3, 3));
        System.out.println("[BaseAbilitiesTest]    -> OK: IllegalArgumentException levee pour score = 19");

        System.out.println("[BaseAbilitiesTest] 4. Rejet d'une Map incomplete");
        assertThrows(IllegalArgumentException.class, () -> new BaseAbilities(Map.of(Ability.STRENGTH, 10)));
        System.out.println("[BaseAbilitiesTest]    -> OK: IllegalArgumentException levee pour Map incomplete");
    }
}

package epic.domain.hero.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BaseAbilitiesTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[BaseAbilitiesTest] 1. Vérification d'un score de Force valide (18)");
        assertEquals(18, new BaseAbilities(18, 3, 3, 3, 3, 3).score(Ability.STRENGTH));
        System.out.println("[BaseAbilitiesTest]    -> OK: STRENGTH = 18 accepté");

        System.out.println("[BaseAbilitiesTest] 2. Rejet d'un score inférieur à 3 (2)");
        assertThrows(IllegalArgumentException.class, () -> new BaseAbilities(2, 3, 3, 3, 3, 3));
        System.out.println("[BaseAbilitiesTest]    -> OK: IllegalArgumentException levée pour score = 2");

        System.out.println("[BaseAbilitiesTest] 3. Rejet d'un score supérieur à 18 (19)");
        assertThrows(IllegalArgumentException.class, () -> new BaseAbilities(19, 3, 3, 3, 3, 3));
        System.out.println("[BaseAbilitiesTest]    -> OK: IllegalArgumentException levée pour score = 19");
    }
}

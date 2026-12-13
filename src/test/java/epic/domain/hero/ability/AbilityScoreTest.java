package epic.domain.hero.ability;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AbilityScoreTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[AbilityScoreTest] 1. Verification du modificateur pour score 3 -> -4");
        assertEquals(-4, new AbilityScore(3).modifier());
        System.out.println("[AbilityScoreTest]    -> OK: score 3 => modificateur -4");

        System.out.println("[AbilityScoreTest] 2. Verification du modificateur pour score 9 -> -1");
        assertEquals(-1, new AbilityScore(9).modifier());
        System.out.println("[AbilityScoreTest]    -> OK: score 9 => modificateur -1");

        System.out.println("[AbilityScoreTest] 3. Verification du modificateur pour score 20 -> +5");
        assertEquals(5, new AbilityScore(20).modifier());
        System.out.println("[AbilityScoreTest]    -> OK: score 20 => modificateur +5");
    }
}

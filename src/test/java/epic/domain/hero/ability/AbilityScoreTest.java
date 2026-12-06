package epic.domain.hero.ability;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class AbilityScoreTest {
 @Test void verifiesBehavior() { assertEquals(-4,new AbilityScore(3).modifier()); assertEquals(-1,new AbilityScore(9).modifier()); assertEquals(5,new AbilityScore(20).modifier()); }
}

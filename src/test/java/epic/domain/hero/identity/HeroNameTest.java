package epic.domain.hero.identity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HeroNameTest {
 @Test void verifiesBehavior() { assertEquals("éowyn", new HeroName("Éowyn").uniquenessKey()); for (String name : new String[]{"A", " Mage", "Mage123", "Mage ", "a".repeat(31)}) assertThrows(IllegalArgumentException.class, () -> new HeroName(name)); assertEquals("Jean Pierre", new HeroName("Jean Pierre").value()); }
}

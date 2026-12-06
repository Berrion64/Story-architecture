package epic.domain.hero.heroClass;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HeroClassTest {
 @Test void verifiesBehavior() { assertEquals(10,HeroClass.MAGE.initialMagic()); assertTrue(HeroClass.MAGE.initialArmorId().isEmpty()); assertFalse(ClassRestrictions.allowsArmor(HeroClass.MAGE,"LIGHT")); assertTrue(ClassRestrictions.allowsWeapon(HeroClass.RANGER,"BOW",false)); }
}

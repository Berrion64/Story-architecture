package epic.domain.hero.heroClass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroClassTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[HeroClassTest] 1. Verification de la magie initiale du Mage (10)");
        assertEquals(10, HeroClass.MAGE.initialMagic());
        System.out.println("[HeroClassTest]    -> OK: initialMagic = " + HeroClass.MAGE.initialMagic());

        System.out.println("[HeroClassTest] 2. Verification de l'absence d'armure initiale du Mage");
        assertTrue(HeroClass.MAGE.initialArmorId().isEmpty());
        System.out.println("[HeroClassTest]    -> OK: aucune armure initiale");

        System.out.println("[HeroClassTest] 3. Verification de la restriction d'armure LIGHT pour Mage");
        assertFalse(ClassRestrictions.allowsArmor(HeroClass.MAGE, "LIGHT"));
        System.out.println("[HeroClassTest]    -> OK: armure LIGHT refusee au Mage");

        System.out.println("[HeroClassTest] 4. Verification de l'autorisation de l'arc (BOW) pour Ranger");
        assertTrue(ClassRestrictions.allowsWeapon(HeroClass.RANGER, "BOW", false));
        System.out.println("[HeroClassTest]    -> OK: BOW autorise pour Ranger");
    }
}

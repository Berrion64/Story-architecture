package epic.domain.hero.identity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroNameTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[HeroNameTest] 1. Vérification de la clé d'unicité insensible à la casse pour 'Éowyn'");
        var key = new HeroName("Éowyn").uniquenessKey();
        assertEquals("éowyn", key);
        System.out.println("[HeroNameTest]    -> OK: uniquenessKey = '" + key + "'");

        System.out.println("[HeroNameTest] 2. Rejet des noms invalides (trop court, espaces bordure, chiffres, trop long)");
        for (String name : new String[]{"A", " Mage", "Mage123", "Mage ", "a".repeat(31)}) {
            assertThrows(IllegalArgumentException.class, () -> new HeroName(name));
            System.out.println("[HeroNameTest]    -> OK: rejeté '" + name + "'");
        }

        System.out.println("[HeroNameTest] 3. Acceptation d'un nom composé avec espace interne ('Jean Pierre')");
        var valid = new HeroName("Jean Pierre").value();
        assertEquals("Jean Pierre", valid);
        System.out.println("[HeroNameTest]    -> OK: accepté '" + valid + "'");
    }
}

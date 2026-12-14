package epic.domain.hero.creation;

import epic.domain.hero.ability.*;
import epic.domain.hero.heroClass.*;
import epic.domain.hero.identity.*;
import epic.domain.hero.species.*;
import epic.domain.player.identity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroFactoryTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[HeroFactoryTest] 1. Creation du heros Nain Guerrier (Thorin)");
        var hero = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                new BaseAbilities(10, 10, 14, 10, 10, 10)
        );

        System.out.println("[HeroFactoryTest] 2. Verification des PV initiaux (12 base + 3 modificateur CON = 15)");
        assertEquals(15, hero.getHitPoints().current());
        System.out.println("[HeroFactoryTest]    -> OK: PV = " + hero.getHitPoints().current());

        System.out.println("[HeroFactoryTest] 3. Verification du niveau et de l'experience initiaux");
        assertEquals(1, hero.getLevel());
        assertEquals(0, hero.getExperience());
        System.out.println("[HeroFactoryTest]    -> OK: niveau = " + hero.getLevel() + ", XP = " + hero.getExperience());

        System.out.println("[HeroFactoryTest] 4. Verification de l'arme de depart");
        assertEquals("longsword", hero.getInitialEquipment().weaponId());
        System.out.println("[HeroFactoryTest]    -> OK: arme initiale = " + hero.getInitialEquipment().weaponId());
    }

    @Test
    void shouldCreateWarriorWithInitialEquipment() {
        var hero = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                new BaseAbilities(15, 12, 14, 10, 10, 8)
        );

        assertEquals(15, hero.getHitPoints().max());
        assertEquals(15, hero.getHitPoints().current());
        assertEquals("longsword", hero.getInitialEquipment().weaponId());
        assertEquals("chain-mail",
                hero.getInitialEquipment().armorId().orElseThrow());
    }

    @Test
    void shouldCreateMageWithInitialMagicAndEquipment() {
        var hero = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Eldrin"),
                Species.ELF,
                HeroClass.MAGE,
                new BaseAbilities(8, 14, 10, 16, 12, 10)
        );

        assertEquals(10, hero.getMagicPoints().current());
        assertEquals(10, hero.getMagicPoints().max());
        assertEquals("staff", hero.getInitialEquipment().weaponId());
        assertTrue(hero.getInitialEquipment().armorId().isEmpty());
    }
}

package epic.domain.hero.creation;

import epic.domain.hero.ability.*;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.*;
import epic.domain.hero.identity.*;
import epic.domain.hero.species.*;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.RestrictionsClasse;
import epic.domain.player.identity.*;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroFactoryTest {

    private final HeroFactory factory = new HeroFactory(
            new EquipementInitial(
                    CatalogueMemoire.parDefaut(),
                    new Equipement(RestrictionsClasse.parDefaut())
            )
    );

    private Hero creerHero(HeroClass classe) {
        return factory.create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.DWARF,
                classe,
                new BaseAbilities(15, 12, 14, 10, 10, 8)
        );
    }

    @Test
    void verifiesBehavior() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        assertEquals(15, hero.getHitPoints().current());
        assertEquals(15, hero.getHitPoints().max());
        assertEquals(1, hero.getLevel());
        assertEquals(0, hero.getExperience());
        assertEquals("longsword",
                hero.getInitialEquipment().weaponId());
    }

    @Test
    void shouldCreateWarriorWithInitialEquipment() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        assertEquals(2, hero.nombreObjets());
        assertEquals("epee_longue",
                hero.armeEquipee().orElseThrow().cle());
        assertEquals("armure_mailles",
                hero.armureEquipee().orElseThrow().cle());
        assertEquals(16, hero.classeArmureBase());
    }

    @Test
    void shouldCreateMageWithInitialMagicAndEquipment() {
        Hero hero = creerHero(HeroClass.MAGE);

        assertEquals(10, hero.getMagicPoints().current());
        assertEquals(10, hero.getMagicPoints().max());
        assertEquals(1, hero.nombreObjets());
        assertEquals("baton",
                hero.armeEquipee().orElseThrow().cle());
        assertTrue(hero.armureEquipee().isEmpty());
        assertEquals(11, hero.classeArmureBase());
    }

    @Test
    void shouldCreateRangerWithInitialEquipment() {
        Hero hero = creerHero(HeroClass.RANGER);

        assertEquals(2, hero.nombreObjets());
        assertEquals("arc",
                hero.armeEquipee().orElseThrow().cle());
        assertEquals("armure_cuir",
                hero.armureEquipee().orElseThrow().cle());
        assertEquals(12, hero.classeArmureBase());
    }

    @Test
    void shouldCreateClericWithInitialEquipment() {
        Hero hero = creerHero(HeroClass.CLERIC);

        assertEquals(8, hero.getMagicPoints().current());
        assertEquals(2, hero.nombreObjets());
        assertEquals("masse",
                hero.armeEquipee().orElseThrow().cle());
        assertEquals("armure_mailles",
                hero.armureEquipee().orElseThrow().cle());
        assertEquals(16, hero.classeArmureBase());
    }

    @Test
    void shouldCreateDistinctEquipmentForEachHero() {
        Hero premier = creerHero(HeroClass.WARRIOR);
        Hero second = creerHero(HeroClass.WARRIOR);

        assertNotEquals(
                premier.armeEquipee().orElseThrow().id(),
                second.armeEquipee().orElseThrow().id()
        );

        assertNotEquals(
                premier.armureEquipee().orElseThrow().id(),
                second.armureEquipee().orElseThrow().id()
        );
    }
}
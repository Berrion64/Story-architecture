package epic.domain.hero.species;

import epic.domain.hero.ability.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpeciesTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[SpeciesTest] 1. Caracteristiques de base (18, 18, 18, 3, 10, 10)");
        var base = new BaseAbilities(18, 18, 18, 3, 10, 10);

        int orcInt = Species.ORC.applyTo(base).score(Ability.INTELLIGENCE).value();
        assertEquals(2, orcInt);
        System.out.println("[SpeciesTest]    -> OK: ORC INT (3 - 1) = " + orcInt);

        int elfDex = Species.ELF.applyTo(base).score(Ability.DEXTERITY).value();
        assertEquals(20, elfDex);
        System.out.println("[SpeciesTest]    -> OK: ELF DEX (18 + 2) = " + elfDex);

        int dwarfCon = Species.DWARF.applyTo(base).score(Ability.CONSTITUTION).value();
        assertEquals(20, dwarfCon);
        System.out.println("[SpeciesTest]    -> OK: DWARF CON (18 + 2) = " + dwarfCon);

        int humanCha = Species.HUMAN.applyTo(base).score(Ability.CHARISMA).value();
        assertEquals(11, humanCha);
        System.out.println("[SpeciesTest]    -> OK: HUMAN CHA (10 + 1) = " + humanCha);
    }

    @Test
    void shouldApplyHumanBonuses() {
        var base = new BaseAbilities(10, 10, 10, 10, 10, 10);
        var abilities = Species.HUMAN.applyTo(base);

        for (Ability ability : Ability.values()) {
            assertEquals(11, abilities.score(ability).value());
        }
    }

    @Test
    void shouldApplyElfBonuses() {
        var base = new BaseAbilities(10, 10, 10, 10, 10, 10);
        var abilities = Species.ELF.applyTo(base);

        assertEquals(10, abilities.score(Ability.STRENGTH).value());
        assertEquals(12, abilities.score(Ability.DEXTERITY).value());
        assertEquals(10, abilities.score(Ability.CONSTITUTION).value());
        assertEquals(11, abilities.score(Ability.INTELLIGENCE).value());
        assertEquals(10, abilities.score(Ability.WISDOM).value());
        assertEquals(10, abilities.score(Ability.CHARISMA).value());
    }

    @Test
    void shouldApplyDwarfBonuses() {
        var base = new BaseAbilities(10, 10, 10, 10, 10, 10);
        var abilities = Species.DWARF.applyTo(base);

        assertEquals(11, abilities.score(Ability.STRENGTH).value());
        assertEquals(10, abilities.score(Ability.DEXTERITY).value());
        assertEquals(12, abilities.score(Ability.CONSTITUTION).value());
        assertEquals(10, abilities.score(Ability.INTELLIGENCE).value());
        assertEquals(10, abilities.score(Ability.WISDOM).value());
        assertEquals(10, abilities.score(Ability.CHARISMA).value());
    }

    @Test
    void shouldApplyOrcBonuses() {
        var base = new BaseAbilities(10, 10, 10, 10, 10, 10);
        var abilities = Species.ORC.applyTo(base);

        assertEquals(12, abilities.score(Ability.STRENGTH).value());
        assertEquals(10, abilities.score(Ability.DEXTERITY).value());
        assertEquals(11, abilities.score(Ability.CONSTITUTION).value());
        assertEquals(9, abilities.score(Ability.INTELLIGENCE).value());
        assertEquals(10, abilities.score(Ability.WISDOM).value());
        assertEquals(10, abilities.score(Ability.CHARISMA).value());
    }
}

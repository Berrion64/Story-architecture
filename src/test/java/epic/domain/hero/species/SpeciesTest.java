package epic.domain.hero.species;

import epic.domain.hero.ability.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpeciesTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[SpeciesTest] 1. Caractéristiques de base (18, 18, 18, 3, 10, 10)");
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
}

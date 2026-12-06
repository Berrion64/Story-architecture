package epic.domain.hero.species;

import epic.domain.hero.ability.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SpeciesTest {
 @Test void verifiesBehavior() { var base=new BaseAbilities(18,18,18,3,10,10); assertEquals(2,Species.ORC.applyTo(base).score(Ability.INTELLIGENCE).value()); assertEquals(20,Species.ELF.applyTo(base).score(Ability.DEXTERITY).value()); assertEquals(20,Species.DWARF.applyTo(base).score(Ability.CONSTITUTION).value()); assertEquals(11,Species.HUMAN.applyTo(base).score(Ability.CHARISMA).value()); }
}

package epic.domain.hero.creation;

import epic.domain.hero.identity.*; import epic.domain.player.identity.*; import epic.domain.hero.ability.*; import epic.domain.hero.species.*; import epic.domain.hero.heroClass.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HeroFactoryTest {
 @Test void verifiesBehavior() { var hero=new HeroFactory().create(PlayerId.generate(),new HeroName("Thorin"),Species.DWARF,HeroClass.WARRIOR,new BaseAbilities(10,10,14,10,10,10)); assertEquals(15,hero.getHitPoints().current()); assertEquals(1,hero.getLevel()); assertEquals(0,hero.getExperience()); assertEquals("longsword",hero.getInitialEquipment().weaponId()); }
}

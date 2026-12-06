package epic.api.hero.mapper;

import epic.domain.hero.creation.*; import epic.domain.hero.identity.*; import epic.domain.player.identity.*; import epic.domain.hero.ability.*; import epic.domain.hero.species.*; import epic.domain.hero.heroClass.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class HeroMapperTest {
 @Test void verifiesBehavior() { var hero=new HeroFactory().create(PlayerId.generate(),new HeroName("Aria"),Species.HUMAN,HeroClass.MAGE,new BaseAbilities(10,10,10,10,10,10)); var response=new HeroMapper().map(hero); assertEquals(10,response.magicPoints().max()); assertNull(response.initialArmorId()); assertEquals(6,response.abilities().size()); }
}

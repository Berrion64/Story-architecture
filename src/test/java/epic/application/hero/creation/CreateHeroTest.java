package epic.application.hero.creation;

import epic.application.player.creation.*; import epic.infrastructure.persistence.memory.player.*; import epic.infrastructure.persistence.memory.hero.*; import epic.domain.hero.creation.*; import epic.domain.hero.repository.*; import epic.domain.hero.ability.*; import epic.domain.hero.species.*; import epic.domain.hero.heroClass.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class CreateHeroTest {
 @Test void verifiesBehavior() { var players=new InMemoryPlayerRepository(); var heroes=new InMemoryHeroRepository(); var owner=new CreatePlayer(players).execute("Arthur").getId(); var service=new CreateHero(players,heroes,new HeroFactory()); var base=new BaseAbilities(10,10,10,10,10,10); service.execute(new CreateHeroCommand(owner,"Aria",Species.HUMAN,HeroClass.MAGE,base)); assertThrows(DuplicateHeroNameException.class,()->service.execute(new CreateHeroCommand(owner,"aria",Species.HUMAN,HeroClass.MAGE,base))); assertEquals(1,heroes.findByOwner(owner).size()); }
}

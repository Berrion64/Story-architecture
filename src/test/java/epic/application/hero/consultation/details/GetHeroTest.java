package epic.application.hero.consultation.details;

import epic.domain.hero.creation.*; import epic.domain.hero.identity.*; import epic.domain.player.identity.*; import epic.domain.hero.ability.*; import epic.domain.hero.species.*; import epic.domain.hero.heroClass.*; import epic.infrastructure.persistence.memory.hero.*; import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GetHeroTest {
 @Test void verifiesBehavior() { var repo=new InMemoryHeroRepository(); var owner=PlayerId.generate(); var hero=new HeroFactory().create(owner,new HeroName("Aria"),Species.HUMAN,HeroClass.MAGE,new BaseAbilities(10,10,10,10,10,10)); repo.add(hero); var service=new GetHero(repo); assertEquals(hero,service.execute(owner,hero.getId())); assertThrows(NoSuchElementException.class,()->service.execute(PlayerId.generate(),hero.getId())); }
}

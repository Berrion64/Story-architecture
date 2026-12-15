package epic.application.hero.consultation.details;

import epic.domain.hero.ability.*;
import epic.domain.hero.creation.*;
import epic.domain.hero.heroClass.*;
import epic.domain.hero.identity.*;
import epic.domain.hero.species.*;
import epic.domain.player.identity.*;
import epic.infrastructure.persistence.memory.hero.*;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class GetHeroTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[GetHeroTest] 1. Initialisation du depot et ajout du heros Aria");
        var repo = new InMemoryHeroRepository();
        var owner = PlayerId.generate();
        var hero = new HeroFactory().create(
                owner,
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.MAGE,
                new BaseAbilities(10, 10, 10, 10, 10, 10)
        );
        repo.add(hero);
        var service = new GetHero(repo);

        System.out.println("[GetHeroTest] 2. Consultation du heros par son proprietaire");
        var found = service.execute(owner, hero.getId());
        assertEquals(hero, found);
        System.out.println("[GetHeroTest]    -> OK: heros recupere = " + found.getName());

        System.out.println("[GetHeroTest] 3. Tentative de consultation par un autre joueur");
        assertThrows(NoSuchElementException.class, () -> service.execute(PlayerId.generate(), hero.getId()));
        System.out.println("[GetHeroTest]    -> OK: NoSuchElementException levee pour un proprietaire different");
    }
}

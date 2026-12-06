package epic.application.hero.creation;

import epic.application.player.creation.*;
import epic.domain.hero.ability.*;
import epic.domain.hero.creation.*;
import epic.domain.hero.heroClass.*;
import epic.domain.hero.repository.*;
import epic.domain.hero.species.*;
import epic.infrastructure.persistence.memory.hero.*;
import epic.infrastructure.persistence.memory.player.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CreateHeroTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[CreateHeroTest] 1. Creation du joueur Arthur");
        var players = new InMemoryPlayerRepository();
        var heroes = new InMemoryHeroRepository();
        var owner = new CreatePlayer(players).execute("Arthur").getId();
        var service = new CreateHero(players, heroes, new HeroFactory());
        var base = new BaseAbilities(10, 10, 10, 10, 10, 10);

        System.out.println("[CreateHeroTest] 2. Creation du heros 'Aria'");
        service.execute(new CreateHeroCommand(owner, "Aria", Species.HUMAN, HeroClass.MAGE, base));
        System.out.println("[CreateHeroTest]    -> OK: heros 'Aria' cree");

        System.out.println("[CreateHeroTest] 3. Tentative de creation d'un doublon 'aria' (insensible a la casse)");
        assertThrows(
                DuplicateHeroNameException.class,
                () -> service.execute(new CreateHeroCommand(owner, "aria", Species.HUMAN, HeroClass.MAGE, base))
        );
        System.out.println("[CreateHeroTest]    -> OK: DuplicateHeroNameException levee");

        assertEquals(1, heroes.findByOwner(owner).size());
        System.out.println("[CreateHeroTest]    -> OK: nombre de heros du joueur = " + heroes.findByOwner(owner).size());
    }
}

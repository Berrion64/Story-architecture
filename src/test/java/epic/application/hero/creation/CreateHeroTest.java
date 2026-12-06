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
        System.out.println("[CreateHeroTest] 1. Création du joueur Arthur");
        var players = new InMemoryPlayerRepository();
        var heroes = new InMemoryHeroRepository();
        var owner = new CreatePlayer(players).execute("Arthur").getId();
        var service = new CreateHero(players, heroes, new HeroFactory());
        var base = new BaseAbilities(10, 10, 10, 10, 10, 10);

        System.out.println("[CreateHeroTest] 2. Création du héros 'Aria'");
        service.execute(new CreateHeroCommand(owner, "Aria", Species.HUMAN, HeroClass.MAGE, base));
        System.out.println("[CreateHeroTest]    -> OK: héros 'Aria' créé");

        System.out.println("[CreateHeroTest] 3. Tentative de création d'un doublon 'aria' (insensible à la casse)");
        assertThrows(DuplicateHeroNameException.class, () -> service.execute(new CreateHeroCommand(owner, "aria", Species.HUMAN, HeroClass.MAGE, base)));
        System.out.println("[CreateHeroTest]    -> OK: DuplicateHeroNameException levée");

        assertEquals(1, heroes.findByOwner(owner).size());
        System.out.println("[CreateHeroTest]    -> OK: nombre de héros du joueur = " + heroes.findByOwner(owner).size());
    }
}

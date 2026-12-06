package epic.api.hero.mapper;

import epic.domain.hero.ability.*;
import epic.domain.hero.creation.*;
import epic.domain.hero.heroClass.*;
import epic.domain.hero.identity.*;
import epic.domain.hero.species.*;
import epic.domain.player.identity.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroMapperTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[HeroMapperTest] 1. Création d'un héros Mage (Aria)");
        var hero = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.MAGE,
                new BaseAbilities(10, 10, 10, 10, 10, 10)
        );
        System.out.println("[HeroMapperTest] 2. Mapping du héros vers HeroResponse");
        var response = new HeroMapper().map(hero);

        assertEquals(10, response.magicPoints().max());
        System.out.println("[HeroMapperTest]    -> OK: magicPoints max = " + response.magicPoints().max());

        assertNull(response.initialArmorId());
        System.out.println("[HeroMapperTest]    -> OK: initialArmorId = null");

        assertEquals(6, response.abilities().size());
        System.out.println("[HeroMapperTest]    -> OK: nombre de caractéristiques = " + response.abilities().size());
    }
}

package epic.api.hero.mapper;

import epic.domain.hero.ability.*;
import epic.domain.hero.creation.*;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.*;
import epic.domain.hero.identity.*;
import epic.domain.hero.species.*;
import epic.domain.heros.*;
import epic.domain.player.identity.*;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroMapperTest {

    private final CatalogueMemoire catalogue =
            CatalogueMemoire.parDefaut();

    private final HeroFactory factory = new HeroFactory(
            new EquipementInitial(
                    catalogue,
                    new Equipement(RestrictionsClasse.parDefaut())
            )
    );

    private final HeroMapper mapper = new HeroMapper();

    private Hero creerHero(HeroClass classe) {
        return factory.create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                classe,
                new BaseAbilities(10, 10, 10, 10, 10, 10)
        );
    }

    @Test
    void verifiesBehavior() {
        Hero hero = creerHero(HeroClass.MAGE);

        var response = mapper.map(hero);

        assertEquals(10, response.magicPoints().max());
        assertNull(response.initialArmorId());
        assertEquals(6, response.abilities().size());
    }

    @Test
    void shouldMapEquippedWeaponAndArmor() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        var response = mapper.map(hero);

        assertEquals(
                hero.armeEquipee().orElseThrow().id(),
                response.weapon().id()
        );

        assertEquals(
                hero.armureEquipee().orElseThrow().id(),
                response.armor().id()
        );

        assertEquals(2, response.inventory().size());
    }

    @Test
    void shouldMapHeroWithoutArmor() {
        Hero hero = creerHero(HeroClass.MAGE);

        var response = mapper.map(hero);

        assertEquals("Bâton", response.weapon().name());
        assertNull(response.armor());
        assertEquals(1, response.inventory().size());
    }

    @Test
    void shouldMapCurrentWeaponInsteadOfInitialWeapon() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Arme hache = (Arme) catalogue.creer("hache");

        hero.ajouterObjet(hache);
        hero.equiper(hache);

        var response = mapper.map(hero);

        assertEquals(hache.id(), response.weapon().id());
        assertEquals("Hache", response.weapon().name());
        assertEquals(3, response.inventory().size());
    }

    @Test
    void shouldMapRemovedEquipment() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        String armeId = hero.armeEquipee().orElseThrow().id();

        hero.retirerObjet(armeId);

        var response = mapper.map(hero);

        assertNull(response.weapon());
        assertEquals(1, response.inventory().size());
        assertFalse(
                response.inventory().stream()
                        .anyMatch(objet -> objet.id().equals(armeId))
        );
    }
}
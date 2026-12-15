package epic.domain.hero.entity;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.heros.Arme;
import epic.domain.heros.Armure;
import epic.domain.heros.EquipementIncompatibleException;
import epic.domain.heros.InventairePleinException;
import epic.domain.heros.Objet;
import epic.domain.heros.ObjetAbsentException;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroInventoryTest {

    private final CatalogueMemoire catalogue =
            CatalogueMemoire.parDefaut();

    private Hero creerHero(HeroClass classe) {
        return new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                classe,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );
    }

    @Test
    void ajouterUnObjet() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Objet objet = catalogue.creer("potion_soin");

        hero.ajouterObjet(objet);

        assertEquals(1, hero.nombreObjets());
        assertEquals(objet, hero.trouverObjet(objet.id()));
    }

    @Test
    void refuserUnOnziemeObjet() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        for (int i = 0; i < 10; i++) {
            hero.ajouterObjet(catalogue.creer("potion_soin"));
        }

        assertThrows(
                InventairePleinException.class,
                () -> hero.ajouterObjet(
                        catalogue.creer("potion_soin")
                )
        );

        assertEquals(10, hero.nombreObjets());
    }

    @Test
    void equiperUneArmeAutorisee() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Arme arme = (Arme) catalogue.creer("hache");

        hero.ajouterObjet(arme);
        hero.equiper(arme);

        assertEquals(arme, hero.armeEquipee().orElseThrow());
    }

    @Test
    void refuserUneArmeIncompatible() {
        Hero hero = creerHero(HeroClass.MAGE);
        Arme arme = (Arme) catalogue.creer("epee_longue");

        hero.ajouterObjet(arme);

        assertThrows(
                EquipementIncompatibleException.class,
                () -> hero.equiper(arme)
        );

        assertTrue(hero.armeEquipee().isEmpty());
    }

    @Test
    void refuserUneArmeNonPossedee() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Arme arme = (Arme) catalogue.creer("hache");

        assertThrows(
                ObjetAbsentException.class,
                () -> hero.equiper(arme)
        );
    }

    @Test
    void retirerUneArmeEquipee() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Arme arme = (Arme) catalogue.creer("hache");

        hero.ajouterObjet(arme);
        hero.equiper(arme);
        hero.retirerObjet(arme.id());

        assertTrue(hero.armeEquipee().isEmpty());
        assertEquals(0, hero.nombreObjets());
    }

    @Test
    void calculerClasseArmureSansArmure() {
        Hero hero = creerHero(HeroClass.MAGE);

        assertEquals(12, hero.classeArmureBase());
    }

    @Test
    void calculerClasseArmureLegere() {
        Hero hero = creerHero(HeroClass.RANGER);
        Armure armure = (Armure) catalogue.creer("armure_cuir");

        hero.ajouterObjet(armure);
        hero.equiper(armure);

        assertEquals(13, hero.classeArmureBase());
    }

    @Test
    void calculerClasseArmureLourde() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Armure armure = (Armure) catalogue.creer("armure_mailles");

        hero.ajouterObjet(armure);
        hero.equiper(armure);

        assertEquals(16, hero.classeArmureBase());
    }

    @Test
    void refuserUneArmurePourUnMage() {
        Hero hero = creerHero(HeroClass.MAGE);
        Armure armure = (Armure) catalogue.creer("armure_cuir");

        hero.ajouterObjet(armure);

        assertThrows(
                EquipementIncompatibleException.class,
                () -> hero.equiper(armure)
        );

        assertTrue(hero.armureEquipee().isEmpty());
    }

    @Test
    void desequiperUneArmeSansLaRetirer() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Arme arme = (Arme) catalogue.creer("hache");

        hero.ajouterObjet(arme);
        hero.equiper(arme);
        hero.desequiperArme();

        assertTrue(hero.armeEquipee().isEmpty());
        assertEquals(1, hero.nombreObjets());
        assertEquals(arme, hero.trouverObjet(arme.id()));
    }

    @Test
    void desequiperUneArmureSansLaRetirer() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Armure armure =
                (Armure) catalogue.creer("armure_mailles");

        hero.ajouterObjet(armure);
        hero.equiper(armure);
        hero.desequiperArmure();

        assertTrue(hero.armureEquipee().isEmpty());
        assertEquals(1, hero.nombreObjets());
        assertEquals(armure, hero.trouverObjet(armure.id()));
        assertEquals(12, hero.classeArmureBase());
    }
}
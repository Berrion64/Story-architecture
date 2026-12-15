package epic;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import epic.domain.erreur.CodeErreur;
import epic.domain.heros.*;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroServicesTest {

    private final CatalogueMemoire catalogue =
            CatalogueMemoire.parDefaut();

    private final Equipement equipement =
            new Equipement(RestrictionsClasse.parDefaut());

    private final HeroFactory factory =
            new HeroFactory(
                    new EquipementInitial(catalogue, equipement)
            );

    private Hero creerHero(HeroClass classe) {
        return factory.create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                classe,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );
    }

    private Objet donner(Hero hero, String cle) {
        Objet objet = catalogue.creer(cle);
        hero.ajouterObjet(objet);
        return objet;
    }

    @Test
    void guerrierPeutChangerArme() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Objet hache = donner(hero, "hache");

        equipement.equiperArme(hero, hache.id());

        assertEquals(
                hache.id(),
                equipement.getArmeEquipee(hero)
                        .orElseThrow().id()
        );
    }

    @Test
    void guerrierPeutChangerArmure() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Objet cuir = donner(hero, "armure_cuir");

        equipement.equiperArmure(hero, cuir.id());

        assertEquals(
                cuir.id(),
                equipement.getArmureEquipee(hero)
                        .orElseThrow().id()
        );

        assertEquals(13, equipement.getCABase(hero));
    }

    @Test
    void mageNePeutPasEquiperEpee() {
        Hero hero = creerHero(HeroClass.MAGE);
        Objet epee = donner(hero, "epee_longue");

        String armeInitiale = hero.armeEquipee()
                .orElseThrow().id();

        assertEquals(
                CodeErreur.EQUIPEMENT_INCOMPATIBLE,
                Erreurs.codeDe(
                        () -> equipement.equiperArme(
                                hero, epee.id()
                        )
                )
        );

        assertEquals(
                armeInitiale,
                hero.armeEquipee().orElseThrow().id()
        );
    }

    @Test
    void potionNePeutPasEtreEquipee() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        Objet potion = donner(hero, "potion_soin");

        assertEquals(
                CodeErreur.TYPE_OBJET_INVALIDE,
                Erreurs.codeDe(
                        () -> equipement.equiper(
                                hero, potion.id()
                        )
                )
        );
    }

    @Test
    void potionRendDesPointsDeVie() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        hero.takeDamage(10);

        int pvAvant = hero.getHitPoints().current();

        Objet potion = donner(hero, "potion_soin");

        Potions.ResultatPotion resultat =
                new Potions(new DesFixes(3, 4))
                        .utiliserPotionSoin(hero, potion.id());

        assertEquals(9, resultat.jet());
        assertEquals(9, resultat.pvRendus());
        assertEquals(
                pvAvant + 9,
                hero.getHitPoints().current()
        );
    }

    @Test
    void potionNeDepassePasLesPvMax() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        hero.takeDamage(1);

        Objet potion = donner(hero, "potion_soin");

        Potions.ResultatPotion resultat =
                new Potions(new DesFixes(4, 4))
                        .utiliserPotionSoin(hero, potion.id());

        assertEquals(10, resultat.jet());
        assertEquals(1, resultat.pvRendus());

        assertEquals(
                hero.getHitPoints().max(),
                hero.getHitPoints().current()
        );
    }

    @Test
    void potionEstConsommeeApresUtilisation() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        hero.takeDamage(5);

        Objet potion = donner(hero, "potion_soin");

        new Potions(new DesFixes(2, 2))
                .utiliserPotionSoin(hero, potion.id());

        assertEquals(2, hero.nombreObjets());

        assertTrue(hero.objets().stream()
                .noneMatch(o -> o.id().equals(potion.id())));
    }

    @Test
    void heroSansPvNePeutPasUtiliserPotion() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        hero.takeDamage(hero.getHitPoints().current());

        Objet potion = donner(hero, "potion_soin");

        assertEquals(
                CodeErreur.HEROS_HORS_COMBAT,
                Erreurs.codeDe(
                        () -> new Potions(new DesFixes())
                                .utiliserPotionSoin(
                                        hero, potion.id()
                                )
                )
        );

        assertEquals(0, hero.getHitPoints().current());
        assertTrue(hero.objets().contains(potion));
    }

    @Test
    void potionAbsenteEstRefusee() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        assertEquals(
                CodeErreur.OBJET_INTROUVABLE,
                Erreurs.codeDe(
                        () -> new Potions(new DesFixes())
                                .utiliserPotionSoin(
                                        hero, "inconnu"
                                )
                )
        );
    }
}
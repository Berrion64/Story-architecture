package combat;

import combat.domain.HerosParticipant;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import org.junit.jupiter.api.Test;
import epic.domain.heros.Objet;
import epic.infrastructure.CatalogueMemoire;

import static org.junit.jupiter.api.Assertions.*;

class HerosParticipantTest {

    private Hero creerHero(HeroClass classe) {
        return HeroFactoryTestHelper.creerFactory().create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                classe,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );
    }

    @Test
    void guerrierAvecArmureDeMailles() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        HerosParticipant participant = new HerosParticipant(hero);

        assertEquals(16, participant.getClasseArmure());
    }

    @Test
    void rodeurAvecArmureDeCuir() {
        Hero hero = creerHero(HeroClass.RANGER);
        HerosParticipant participant = new HerosParticipant(hero);

        assertEquals(13, participant.getClasseArmure());
    }

    @Test
    void mageSansArmure() {
        Hero hero = creerHero(HeroClass.MAGE);
        HerosParticipant participant = new HerosParticipant(hero);

        assertEquals(12, participant.getClasseArmure());
    }

    @Test
    void clercAvecArmureDeMailles() {
        Hero hero = creerHero(HeroClass.CLERIC);
        HerosParticipant participant = new HerosParticipant(hero);

        assertEquals(16, participant.getClasseArmure());
    }

    @Test
    void changementArmureRepercuteSurParticipant() {
        Hero hero = creerHero(HeroClass.WARRIOR);
        HerosParticipant participant = new HerosParticipant(hero);

        assertEquals(16, participant.getClasseArmure());

        hero.desequiperArmure();

        assertEquals(12, participant.getClasseArmure());
    }

    @Test
    void conserverIdentifiantsEquipementEntreCombats() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        HerosParticipant premier = new HerosParticipant(hero);
        HerosParticipant second = new HerosParticipant(hero);

        assertEquals(
                premier.getArmeEquipeeId(),
                second.getArmeEquipeeId()
        );

        assertEquals(
                premier.getArmureEquipeeId(),
                second.getArmureEquipeeId()
        );

        assertEquals(2, hero.nombreObjets());
    }

    @Test
    void conserverObjetAjouteEntreCombats() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        HerosParticipant premier = new HerosParticipant(hero);

        Objet potion = CatalogueMemoire.parDefaut()
                .creer("potion_soin");

        premier.ajouterObjetInventaire(potion);

        HerosParticipant second = new HerosParticipant(hero);

        assertEquals(3, second.getInventaire().size());

        assertTrue(second.getInventaire().stream()
                .anyMatch(o -> o.id().equals(potion.id())));
    }

    @Test
    void conserverChangementArmeEntreCombats() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        HerosParticipant premier = new HerosParticipant(hero);

        Objet hache = CatalogueMemoire.parDefaut()
                .creer("hache");

        premier.ajouterObjetInventaire(hache);
        premier.setArmeEquipeeId(hache.id());

        HerosParticipant second = new HerosParticipant(hero);

        assertEquals(hache.id(), second.getArmeEquipeeId());
        assertEquals(3, second.getInventaire().size());
    }

    @Test
    void nePasRecreerObjetRetireEntreCombats() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        HerosParticipant premier = new HerosParticipant(hero);

        Objet potion = CatalogueMemoire.parDefaut()
                .creer("potion_soin");

        premier.ajouterObjetInventaire(potion);
        assertTrue(premier.retirerObjetInventaire(potion));

        HerosParticipant second = new HerosParticipant(hero);

        assertEquals(2, second.getInventaire().size());

        assertTrue(second.getInventaire().stream()
                .noneMatch(o -> o.id().equals(potion.id())));
    }

    @Test
    void nePasRecreerArmeInitialeRetiree() {
        Hero hero = creerHero(HeroClass.WARRIOR);

        HerosParticipant premier = new HerosParticipant(hero);

        Objet arme = hero.armeEquipee().orElseThrow();

        assertTrue(premier.retirerObjetInventaire(arme));

        HerosParticipant second = new HerosParticipant(hero);

        assertNull(second.getArmeEquipeeId());
        assertEquals(1, second.getInventaire().size());
    }
}
package epic;

import epic.domain.hero.ability.Ability;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.entity.Hero;
import epic.domain.progression.ExperienceNegativeException;
import epic.domain.progression.ServiceProgression;
import epic.domain.progression.ServiceProgression.ResultatXp;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceProgressionTest {
    private final ServiceProgression service = new ServiceProgression();

    @Test void xpDistribueeEgalement_100XpPourTroisHeros_33ChacunLeResteEstPerdu() {
        List<Hero> groupe = List.of(HeroMock.guerrier(), HeroMock.guerrier(), HeroMock.guerrier());

        List<ResultatXp> resultats = service.distribuerXp(groupe, 100);

        assertEquals(3, resultats.size());
        for (Hero heros : groupe) {
            assertEquals(33, heros.getExperience());
        }
        assertEquals(33, resultats.get(0).xpGagne());
    }

    @Test void xpDistribueeEgalement_divisionExacte() {
        List<Hero> groupe = List.of(HeroMock.guerrier(), HeroMock.guerrier());

        service.distribuerXp(groupe, 100);

        assertEquals(50, groupe.get(0).getExperience());
        assertEquals(50, groupe.get(1).getExperience());
    }

    @Test void xpMoinsGrandeQueLeNombreDeHeros_personneNeGagneRien() {
        List<Hero> groupe = List.of(HeroMock.guerrier(), HeroMock.guerrier(), HeroMock.guerrier());

        service.distribuerXp(groupe, 2);

        assertEquals(0, groupe.get(0).getExperience());
    }

    @Test void lXpSAccumuleEntreLesRencontres() {
        Hero heros = HeroMock.guerrier();

        service.distribuerXp(List.of(heros), 50);
        service.distribuerXp(List.of(heros), 100);

        assertEquals(150, heros.getExperience());
    }

    @Test void groupeVide_neFaitRienEtNeDivisePasParZero() {
        assertTrue(service.distribuerXp(List.of(), 100).isEmpty());
    }

    @Test void xpNegative_estRefusee() {
        assertThrows(ExperienceNegativeException.class, () -> service.distribuerXp(List.of(HeroMock.guerrier()), -1));
    }

    @Test void sousLeSeuilDeNiveau2_leHerosResteNiveau1() {
        Hero heros = HeroMock.guerrier();

        service.distribuerXp(List.of(heros), 299);

        assertEquals(1, heros.getLevel());
        assertEquals(14, heros.getHitPoints().max());
    }

    @Test void atteindre300Xp_donneLeNiveau2_etLesPvMaxEtActuelsAugmententDuMemeMontant() {
        Hero guerrier = HeroMock.guerrier();
        HeroMock.blesser(guerrier, 5);

        ResultatXp resultat = service.distribuerXp(List.of(guerrier), 300).get(0);

        assertEquals(2, guerrier.getLevel());
        assertEquals(22, guerrier.getHitPoints().max());
        assertEquals(13, guerrier.getHitPoints().current());
        assertEquals(1, resultat.ancienNiveau());
        assertEquals(2, resultat.nouveauNiveau());
        assertEquals(8, resultat.niveauxGagnes().get(0).pvMaxGagnes());
    }

    @Test void gainDePvMax_PvDeBaseDeLaClasseDivisesParDeuxPlusModificateurDeConstitution() {
        assertEquals(8, pvMaxGagnesAuNiveau2(HeroClass.WARRIOR));
        assertEquals(7, pvMaxGagnesAuNiveau2(HeroClass.RANGER));
        assertEquals(7, pvMaxGagnesAuNiveau2(HeroClass.CLERIC));
        assertEquals(5, pvMaxGagnesAuNiveau2(HeroClass.MAGE));
    }

    private int pvMaxGagnesAuNiveau2(HeroClass classe) {
        Hero heros = HeroMock.creer(classe);
        return service.distribuerXp(List.of(heros), 300).get(0).niveauxGagnes().get(0).pvMaxGagnes();
    }

    @Test void lAugmentationMinimaleEstToujoursDe1Pv() {
        Hero mage = HeroMock.avecCaracteristique(HeroClass.MAGE, Ability.CONSTITUTION, 3);
        int pvMaxAvant = mage.getHitPoints().max();

        service.distribuerXp(List.of(mage), 300);

        assertEquals(pvMaxAvant + 1, mage.getHitPoints().max());
    }

    @Test void plusieursNiveauxDUnCoup_chaqueNiveauDonneSesPv() {
        Hero guerrier = HeroMock.guerrier();

        ResultatXp resultat = service.distribuerXp(List.of(guerrier), 900).get(0);

        assertEquals(3, guerrier.getLevel());
        assertEquals(14 + 8 + 8, guerrier.getHitPoints().max());
        assertEquals(2, resultat.niveauxGagnes().size());
        assertEquals(2, resultat.niveauxGagnes().get(0).niveau());
        assertEquals(3, resultat.niveauxGagnes().get(1).niveau());
    }

    @Test void leNiveauMaximalEstLe5_etLXpContinueDeSAccumuler() {
        Hero guerrier = HeroMock.guerrier();

        service.distribuerXp(List.of(guerrier), 100_000);
        ResultatXp suivant = service.distribuerXp(List.of(guerrier), 500).get(0);

        assertEquals(5, guerrier.getLevel());
        assertEquals(14 + 4 * 8, guerrier.getHitPoints().max());
        assertEquals(100_500, guerrier.getExperience());
        assertTrue(suivant.niveauxGagnes().isEmpty());
    }

    @Test void unHerosHorsCombatQuiMonteDeNiveauResteAZeroPv() {
        Hero guerrier = HeroMock.guerrier();
        HeroMock.blesser(guerrier, 0);

        service.distribuerXp(List.of(guerrier), 300);

        assertEquals(2, guerrier.getLevel());
        assertEquals(0, guerrier.getHitPoints().current());
    }
}

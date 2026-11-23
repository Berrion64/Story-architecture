package epic;

import epic.domain.heros.Caracteristique;
import epic.domain.heros.ClasseHeros;
import epic.domain.heros.Heros;
import epic.domain.progression.ExperienceNegativeException;
import epic.domain.progression.ServiceProgression;
import epic.domain.progression.ServiceProgression.ResultatXp;
import epic.domain.progression.TableNiveaux;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceProgressionTest {
    private final ServiceProgression service = new ServiceProgression(TableNiveaux.parDefaut());

    @Test void xpDistribueeEgalement_100XpPourTroisHeros_33ChacunLeResteEstPerdu() {
        List<Heros> groupe = List.of(HerosMock.guerrier(), HerosMock.guerrier(), HerosMock.guerrier());

        List<ResultatXp> resultats = service.distribuerXp(groupe, 100);

        assertEquals(3, resultats.size());
        for (Heros heros : groupe) {
            assertEquals(33, heros.getXp());
        }
        assertEquals(33, resultats.get(0).xpGagne());
    }

    @Test void xpDistribueeEgalement_divisionExacte() {
        List<Heros> groupe = List.of(HerosMock.guerrier(), HerosMock.guerrier());

        service.distribuerXp(groupe, 100);

        assertEquals(50, groupe.get(0).getXp());
        assertEquals(50, groupe.get(1).getXp());
    }

    @Test void xpMoinsGrandeQueLeNombreDeHeros_personneNeGagneRien() {
        List<Heros> groupe = List.of(HerosMock.guerrier(), HerosMock.guerrier(), HerosMock.guerrier());

        service.distribuerXp(groupe, 2);

        assertEquals(0, groupe.get(0).getXp());
    }

    @Test void lXpSAccumuleEntreLesRencontres() {
        Heros heros = HerosMock.guerrier();

        service.distribuerXp(List.of(heros), 50);
        service.distribuerXp(List.of(heros), 100);

        assertEquals(150, heros.getXp());
    }

    @Test void groupeVide_neFaitRienEtNeDivisePasParZero() {
        assertTrue(service.distribuerXp(List.of(), 100).isEmpty());
    }

    @Test void xpNegative_estRefusee() {
        assertThrows(ExperienceNegativeException.class, () -> service.distribuerXp(List.of(HerosMock.guerrier()), -1));
    }

    @Test void sousLeSeuilDeNiveau2_leHerosResteNiveau1() {
        Heros heros = HerosMock.guerrier();

        service.distribuerXp(List.of(heros), 299);

        assertEquals(1, heros.getNiveau());
        assertEquals(14, heros.getPvMax());
    }

    @Test void atteindre300Xp_donneLeNiveau2_etLesPvMaxAugmentent() {
        Heros guerrier = HerosMock.guerrier();
        HerosMock.blesser(guerrier, 5);

        ResultatXp resultat = service.distribuerXp(List.of(guerrier), 300).get(0);

        assertEquals(2, guerrier.getNiveau());
        assertEquals(22, guerrier.getPvMax());
        assertEquals(5, guerrier.getPvActuels());
        assertEquals(1, resultat.ancienNiveau());
        assertEquals(2, resultat.nouveauNiveau());
        assertEquals(8, resultat.niveauxGagnes().get(0).pvMaxGagnes());
    }

    @Test void gainDePvMax_PvDeBaseDeLaClasseDivisesParDeuxPlusModificateurDeConstitution() {
        assertEquals(8, pvMaxGagnesAuNiveau2(ClasseHeros.GUERRIER));
        assertEquals(7, pvMaxGagnesAuNiveau2(ClasseHeros.RODEUR));
        assertEquals(7, pvMaxGagnesAuNiveau2(ClasseHeros.CLERC));
        assertEquals(5, pvMaxGagnesAuNiveau2(ClasseHeros.MAGE));
    }

    private int pvMaxGagnesAuNiveau2(ClasseHeros classe) {
        Heros heros = HerosMock.creer(classe);
        return service.distribuerXp(List.of(heros), 300).get(0).niveauxGagnes().get(0).pvMaxGagnes();
    }

    @Test void lAugmentationMinimaleEstToujoursDe1Pv() {
        Heros mage = HerosMock.avecCaracteristique(ClasseHeros.MAGE, Caracteristique.CONSTITUTION, 3);
        int pvMaxAvant = mage.getPvMax();

        service.distribuerXp(List.of(mage), 300);

        assertEquals(pvMaxAvant + 1, mage.getPvMax());
    }

    @Test void plusieursNiveauxDUnCoup_chaqueNiveauDonneSesPv() {
        Heros guerrier = HerosMock.guerrier();

        ResultatXp resultat = service.distribuerXp(List.of(guerrier), 900).get(0);

        assertEquals(3, guerrier.getNiveau());
        assertEquals(14 + 8 + 8, guerrier.getPvMax());
        assertEquals(2, resultat.niveauxGagnes().size());
        assertEquals(2, resultat.niveauxGagnes().get(0).niveau());
        assertEquals(3, resultat.niveauxGagnes().get(1).niveau());
    }

    @Test void leNiveauMaximalEstLe5_etLXpContinueDeSAccumuler() {
        Heros guerrier = HerosMock.guerrier();

        service.distribuerXp(List.of(guerrier), 100_000);
        ResultatXp suivant = service.distribuerXp(List.of(guerrier), 500).get(0);

        assertEquals(5, guerrier.getNiveau());
        assertEquals(14 + 4 * 8, guerrier.getPvMax());
        assertEquals(100_500, guerrier.getXp());
        assertTrue(suivant.niveauxGagnes().isEmpty());
    }

    @Test void unHerosHorsCombatQuiMonteDeNiveauResteAZeroPv() {
        Heros guerrier = HerosMock.guerrier();
        HerosMock.blesser(guerrier, 0);

        service.distribuerXp(List.of(guerrier), 300);

        assertEquals(2, guerrier.getNiveau());
        assertEquals(0, guerrier.getPvActuels());
    }
}

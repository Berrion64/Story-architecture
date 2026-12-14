package epic;

import epic.domain.hero.heroClass.HeroClass;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.hero.entity.Hero;
import epic.domain.heros.RestrictionsClasse;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipementInitialTest {
    private final Equipement equipement = new Equipement(RestrictionsClasse.parDefaut());
    private final EquipementInitial equipementInitial =
            new EquipementInitial(CatalogueMemoire.parDefaut(), equipement);

    private Hero nouveauHeros(HeroClass classe) {
        Hero heros = HeroMock.creer(classe);
        equipementInitial.attribuer(heros);
        return heros;
    }

    @Test void guerrier_epeeLongueEtArmureDeMailles() {
        Hero guerrier = nouveauHeros(HeroClass.WARRIOR);

        assertEquals("epee_longue", equipement.getArmeEquipee(guerrier).orElseThrow().cle());
        assertEquals("armure_mailles", equipement.getArmureEquipee(guerrier).orElseThrow().cle());
        assertEquals(2, guerrier.nombreObjets());
        assertEquals(16, equipement.getCABase(guerrier));
    }

    @Test void rodeur_arcEtArmureDeCuir() {
        Hero rodeur = nouveauHeros(HeroClass.RANGER);

        assertEquals("arc", equipement.getArmeEquipee(rodeur).orElseThrow().cle());
        assertEquals("armure_cuir", equipement.getArmureEquipee(rodeur).orElseThrow().cle());
        assertEquals(12, equipement.getCABase(rodeur));
    }

    @Test void mage_batonEtAucuneArmure() {
        Hero mage = nouveauHeros(HeroClass.MAGE);

        assertEquals("baton", equipement.getArmeEquipee(mage).orElseThrow().cle());
        assertTrue(equipement.getArmureEquipee(mage).isEmpty());
        assertEquals(1, mage.nombreObjets());
        assertEquals(11, equipement.getCABase(mage));
    }

    @Test void clerc_masseEtArmureDeMailles() {
        Hero clerc = nouveauHeros(HeroClass.CLERIC);

        assertEquals("masse", equipement.getArmeEquipee(clerc).orElseThrow().cle());
        assertEquals("armure_mailles", equipement.getArmureEquipee(clerc).orElseThrow().cle());
        assertEquals(16, equipement.getCABase(clerc));
    }

    @Test void chaqueClasseDuJeuAUnEquipementInitialUtilisableParElle() {
        for (HeroClass classe : HeroClass.values()) {
            Hero heros = nouveauHeros(classe);

            assertTrue(equipement.getArmeEquipee(heros).isPresent(), classe + " doit avoir une arme équipée");
        }
    }
}

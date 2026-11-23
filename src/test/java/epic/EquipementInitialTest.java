package epic;

import epic.domain.heros.ClasseHeros;
import epic.domain.heros.Equipement;
import epic.domain.heros.EquipementInitial;
import epic.domain.heros.Heros;
import epic.domain.heros.RestrictionsClasse;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipementInitialTest {
    private final Equipement equipement = new Equipement(RestrictionsClasse.parDefaut());
    private final EquipementInitial equipementInitial =
            new EquipementInitial(CatalogueMemoire.parDefaut(), equipement);

    private Heros nouveauHeros(ClasseHeros classe) {
        Heros heros = HerosMock.creer(classe);
        equipementInitial.attribuer(heros);
        return heros;
    }

    @Test void guerrier_epeeLongueEtArmureDeMailles() {
        Heros guerrier = nouveauHeros(ClasseHeros.GUERRIER);

        assertEquals("epee_longue", equipement.getArmeEquipee(guerrier).orElseThrow().cle());
        assertEquals("armure_mailles", equipement.getArmureEquipee(guerrier).orElseThrow().cle());
        assertEquals(2, guerrier.nombreObjets());
        assertEquals(16, equipement.getCABase(guerrier));
    }

    @Test void rodeur_arcEtArmureDeCuir() {
        Heros rodeur = nouveauHeros(ClasseHeros.RODEUR);

        assertEquals("arc", equipement.getArmeEquipee(rodeur).orElseThrow().cle());
        assertEquals("armure_cuir", equipement.getArmureEquipee(rodeur).orElseThrow().cle());
        assertEquals(12, equipement.getCABase(rodeur));
    }

    @Test void mage_batonEtAucuneArmure() {
        Heros mage = nouveauHeros(ClasseHeros.MAGE);

        assertEquals("baton", equipement.getArmeEquipee(mage).orElseThrow().cle());
        assertTrue(equipement.getArmureEquipee(mage).isEmpty());
        assertEquals(1, mage.nombreObjets());
        assertEquals(11, equipement.getCABase(mage));
    }

    @Test void clerc_masseEtArmureDeMailles() {
        Heros clerc = nouveauHeros(ClasseHeros.CLERC);

        assertEquals("masse", equipement.getArmeEquipee(clerc).orElseThrow().cle());
        assertEquals("armure_mailles", equipement.getArmureEquipee(clerc).orElseThrow().cle());
        assertEquals(16, equipement.getCABase(clerc));
    }

    @Test void chaqueClasseDuJeuAUnEquipementInitialUtilisableParElle() {
        for (ClasseHeros classe : ClasseHeros.values()) {
            Heros heros = nouveauHeros(classe);

            assertTrue(equipement.getArmeEquipee(heros).isPresent(), classe + " doit avoir une arme équipée");
        }
    }
}

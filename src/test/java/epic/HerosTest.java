package epic;

import epic.domain.heros.Arme;
import epic.domain.heros.Caracteristique;
import epic.domain.heros.CatalogueObjets;
import epic.domain.heros.ClasseHeros;
import epic.domain.heros.EffetTemporaire;
import epic.domain.heros.Heros;
import epic.domain.heros.ObjetAbsentException;
import epic.infrastructure.CatalogueMemoire;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HerosTest {
    private final CatalogueObjets catalogue = CatalogueMemoire.parDefaut();

    @Test void unHerosNePeutEquiperQuUneArmeQuIlPossede() {
        Heros guerrier = HerosMock.guerrier();
        Arme epeeDUnAutre = (Arme) catalogue.creer("epee_longue");

        assertThrows(ObjetAbsentException.class, () -> guerrier.equiper(epeeDUnAutre));
        assertTrue(guerrier.armeEquipee().isEmpty());
    }

    @Test void unHerosEquipeUneArmeDeSonInventaire() {
        Heros guerrier = HerosMock.guerrier();
        Arme epee = (Arme) catalogue.creer("epee_longue");
        guerrier.ajouterObjet(epee);

        guerrier.equiper(epee);

        assertEquals(epee, guerrier.armeEquipee().orElseThrow());
    }

    @Test void soignerRetourneLesPvReellementRendus() {
        Heros guerrier = HerosMock.guerrierAvecPv(10, 12);

        assertEquals(2, guerrier.soigner(9));
        assertEquals(12, guerrier.getPvActuels());
    }

    @Test void seReposerRestaureToutEtRetireLesEffets() {
        Heros mage = HerosMock.blesser(HerosMock.creer(ClasseHeros.MAGE), 0);
        mage.depenserMagie(10);
        mage.ajouterEffet(new EffetTemporaire("Empoisonné", 2, 1));

        mage.seReposer();

        assertEquals(mage.getPvMax(), mage.getPvActuels());
        assertEquals(10, mage.getMagieActuelle());
        assertTrue(mage.getEffetsActifs().isEmpty());
    }

    @Test void monterDeNiveauAugmenteLesPvMaxSelonLaClasseEtLaConstitution() {
        Heros guerrier = HerosMock.avecCaracteristique(ClasseHeros.GUERRIER, Caracteristique.CONSTITUTION, 16);
        int pvMaxAvant = guerrier.getPvMax();

        int gain = guerrier.monterDeNiveau();

        assertEquals(12 / 2 + 3, gain);
        assertEquals(2, guerrier.getNiveau());
        assertEquals(pvMaxAvant + gain, guerrier.getPvMax());
    }

    @Test void lesEffetsActifsNeSePeuventPasModifierDeLExterieur() {
        Heros guerrier = HerosMock.guerrier();

        assertThrows(UnsupportedOperationException.class,
                () -> guerrier.getEffetsActifs().add(new EffetTemporaire("Étourdi", 1, 0)));
    }
}

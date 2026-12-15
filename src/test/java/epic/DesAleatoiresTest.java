package epic;

import epic.domain.des.Des;
import epic.infrastructure.DesAleatoires;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DesAleatoiresTest {
    @Test void chaqueDeResteDansSesBornes_etLeBonusEstAjoute() {
        Des des = new DesAleatoires(new Random(42));

        for (int essai = 0; essai < 1000; essai++) {
            Des.ResultatDe resultat = des.roll(2, 4, 2);

            assertEquals(2, resultat.jets().size());
            resultat.jets().forEach(jet -> assertTrue(jet >= 1 && jet <= 4, "jet hors bornes : " + jet));
            assertEquals(resultat.jets().get(0) + resultat.jets().get(1) + 2, resultat.total());
            assertEquals(2, resultat.bonus());
        }
    }

    @Test void uneMemeGraineDonneLesMemesJets() {
        Des premier = new DesAleatoires(new Random(7));
        Des second = new DesAleatoires(new Random(7));

        assertEquals(premier.roll(3, 20, 0), second.roll(3, 20, 0));
    }
}

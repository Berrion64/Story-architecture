package epic;

import epic.domain.heros.MagieInsuffisanteException;
import epic.domain.heros.PointsDeMagie;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PointsDeMagieTest {

    @Test void depenserRetireLeCout() {
        assertEquals(6, PointsDeMagie.complets(10).depenser(4).actuels());
    }

    @Test void uneMagieInsuffisanteEstRefusee() {
        PointsDeMagie magie = new PointsDeMagie(3, 10);

        assertThrows(MagieInsuffisanteException.class, () -> magie.depenser(4));
    }

    @Test void laMagieNeDepasseJamaisSonMaximum() {
        assertEquals(10, new PointsDeMagie(15, 10).actuels());
    }

    @Test void restaurerRemetLaMagieAuMaximum() {
        assertEquals(new PointsDeMagie(8, 8), new PointsDeMagie(0, 8).restaurer());
    }
}

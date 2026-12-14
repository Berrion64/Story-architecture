package epic;

import epic.domain.heros.PointsDeVie;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PointsDeVieTest {

    @Test void lesPvActuelsNeDeviennentJamaisNegatifs() {
        PointsDeVie pv = PointsDeVie.complets(12).subirDegats(50);

        assertEquals(0, pv.actuels());
        assertTrue(pv.estAZero());
    }

    @Test void unSoinNeDepasseJamaisLeMaximum() {
        assertEquals(12, new PointsDeVie(10, 12).soigner(8).actuels());
    }

    @Test void leMaximumNEstJamaisInferieurA1() {
        assertEquals(1, PointsDeVie.complets(-3).max());
    }

    @Test void unHerosHorsCombatPeutEtreSoigne() {
        PointsDeVie soigne = new PointsDeVie(0, 12).soigner(1);

        assertEquals(1, soigne.actuels());
    }

    @Test void augmenterLeMaximumNeChangePasLesPvActuels() {
        PointsDeVie pv = new PointsDeVie(5, 12).augmenterMax(8);

        assertEquals(5, pv.actuels());
        assertEquals(20, pv.max());
    }

    @Test void restaurerRemetLesPvAuMaximum() {
        assertEquals(new PointsDeVie(12, 12), new PointsDeVie(0, 12).restaurer());
    }

    @Test void deuxValeursIdentiquesSontEgales() {
        assertEquals(new PointsDeVie(7, 12), new PointsDeVie(7, 12));
    }
}

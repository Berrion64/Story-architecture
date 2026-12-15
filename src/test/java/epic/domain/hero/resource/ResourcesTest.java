package epic.domain.hero.resource;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourcesTest {
    @Test
    void verifiesBehavior() {
        System.out.println("[ResourcesTest] 1. Calcul HitPoints.full(12, +3) -> 15/15");
        assertEquals(new HitPoints(15, 15), HitPoints.full(12, 3));
        System.out.println("[ResourcesTest]    -> OK: HitPoints = 15/15");

        System.out.println("[ResourcesTest] 2. Plancher minimum HitPoints.full(1, -4) -> 1/1");
        assertEquals(new HitPoints(1, 1), HitPoints.full(1, -4));
        System.out.println("[ResourcesTest]    -> OK: HitPoints plancher = 1/1");

        System.out.println("[ResourcesTest] 3. Creation MagicPoints.full(0) -> 0/0");
        assertEquals(new MagicPoints(0, 0), MagicPoints.full(0));
        System.out.println("[ResourcesTest]    -> OK: MagicPoints = 0/0");

        System.out.println("[ResourcesTest] 4. Augmentation HitPoints.increaseBy(9) sur heros blesse (10/15 -> 19/24)");
        assertEquals(new HitPoints(19, 24), new HitPoints(10, 15).increaseBy(9));
        System.out.println("[ResourcesTest]    -> OK: HitPoints = 19/24");

        System.out.println("[ResourcesTest] 5. Rejet de MagicPoints(-1, 10) et HitPoints(11, 10)");
        assertThrows(IllegalArgumentException.class, () -> new MagicPoints(-1, 10));
        System.out.println("[ResourcesTest]    -> OK: MagicPoints negatifs rejetes");
        assertThrows(IllegalArgumentException.class, () -> new HitPoints(11, 10));
        System.out.println("[ResourcesTest]    -> OK: HitPoints current > max rejetes");
    }
}

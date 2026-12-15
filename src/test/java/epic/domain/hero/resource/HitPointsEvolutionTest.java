package epic.domain.hero.resource;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HitPointsEvolutionTest {

    @Test
    void givenFullHitPoints_whenTakingDamage_thenCurrentDecreases() {
        HitPoints hitPoints = new HitPoints(15, 15);

        HitPoints result = hitPoints.takeDamage(5);

        assertEquals(10, result.current());
        assertEquals(15, result.max());
    }

    @Test
    void givenHitPoints_whenTakingExcessiveDamage_thenCurrentIsZero() {
        HitPoints hitPoints = new HitPoints(5, 15);

        HitPoints result = hitPoints.takeDamage(20);

        assertEquals(0, result.current());
    }

    @Test
    void givenDamagedHitPoints_whenHealing_thenCurrentIncreases() {
        HitPoints hitPoints = new HitPoints(5, 15);

        assertEquals(8, hitPoints.heal(3).current());
    }

    @Test
    void givenHitPoints_whenHealingAboveMaximum_thenCurrentIsMaximum() {
        HitPoints hitPoints = new HitPoints(10, 15);

        assertEquals(15, hitPoints.heal(20).current());
    }

    @Test
    void givenDamagedHitPoints_whenRestoring_thenHitPointsAreFull() {
        HitPoints hitPoints = new HitPoints(3, 15);

        assertEquals(new HitPoints(15, 15), hitPoints.restore());
    }

    @Test
    void givenZeroHitPoints_whenCheckingDepletion_thenReturnsTrue() {
        assertTrue(new HitPoints(0, 15).isDepleted());
    }

    @Test
    void givenPositiveHitPoints_whenCheckingDepletion_thenReturnsFalse() {
        assertFalse(new HitPoints(1, 15).isDepleted());
    }

    @Test
    void givenNegativeDamage_whenTakingDamage_thenThrowsException() {
        HitPoints hitPoints = new HitPoints(15, 15);

        assertThrows(IllegalArgumentException.class,
                () -> hitPoints.takeDamage(-1));
    }

    @Test
    void givenNegativeHealing_whenHealing_thenThrowsException() {
        HitPoints hitPoints = new HitPoints(5, 15);

        assertThrows(IllegalArgumentException.class,
                () -> hitPoints.heal(-1));
    }

    @Test
    void givenHitPoints_whenTakingDamage_thenOriginalRemainsUnchanged() {
        HitPoints hitPoints = new HitPoints(15, 15);

        hitPoints.takeDamage(5);

        assertEquals(15, hitPoints.current());
    }
}

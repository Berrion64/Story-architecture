package epic.domain.hero.resource;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MagicPointsEvolutionTest {

    @Test
    void givenEnoughMagic_whenCheckingCost_thenReturnsTrue() {
        MagicPoints magicPoints = new MagicPoints(10, 10);

        assertTrue(magicPoints.canSpend(4));
    }

    @Test
    void givenInsufficientMagic_whenCheckingCost_thenReturnsFalse() {
        MagicPoints magicPoints = new MagicPoints(2, 10);

        assertFalse(magicPoints.canSpend(4));
    }

    @Test
    void givenNegativeCost_whenCheckingCost_thenReturnsFalse() {
        MagicPoints magicPoints = new MagicPoints(10, 10);

        assertFalse(magicPoints.canSpend(-1));
    }

    @Test
    void givenEnoughMagic_whenSpending_thenCurrentDecreases() {
        MagicPoints magicPoints = new MagicPoints(10, 10);

        MagicPoints result = magicPoints.spend(4);

        assertEquals(6, result.current());
        assertEquals(10, result.max());
    }

    @Test
    void givenExactMagicCost_whenSpending_thenCurrentIsZero() {
        MagicPoints magicPoints = new MagicPoints(4, 10);

        assertEquals(0, magicPoints.spend(4).current());
    }

    @Test
    void givenInsufficientMagic_whenSpending_thenThrowsException() {
        MagicPoints magicPoints = new MagicPoints(2, 10);

        assertThrows(IllegalArgumentException.class,
                () -> magicPoints.spend(4));
    }

    @Test
    void givenNegativeCost_whenSpending_thenThrowsException() {
        MagicPoints magicPoints = new MagicPoints(10, 10);

        assertThrows(IllegalArgumentException.class,
                () -> magicPoints.spend(-1));
    }

    @Test
    void givenDepletedMagic_whenRestoring_thenMagicIsFull() {
        MagicPoints magicPoints = new MagicPoints(0, 10);

        assertEquals(new MagicPoints(10, 10), magicPoints.restore());
    }

    @Test
    void givenMagicPoints_whenSpending_thenOriginalRemainsUnchanged() {
        MagicPoints magicPoints = new MagicPoints(10, 10);

        magicPoints.spend(4);

        assertEquals(10, magicPoints.current());
    }
}
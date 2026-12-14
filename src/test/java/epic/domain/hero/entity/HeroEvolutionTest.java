package epic.domain.hero.entity;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroEvolutionTest {

    private Hero hero;

    @BeforeEach
    void setUp() {
        hero = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.MAGE,
                new BaseAbilities(10, 10, 10, 10, 10, 10)
        );
    }

    @Test
    void givenHero_whenTakingDamage_thenHitPointsDecrease() {
        int initialHitPoints = hero.getHitPoints().current();

        hero.takeDamage(3);

        assertEquals(initialHitPoints - 3,
                hero.getHitPoints().current());
    }

    @Test
    void givenHero_whenTakingExcessiveDamage_thenHitPointsAreZero() {
        hero.takeDamage(100);

        assertEquals(0, hero.getHitPoints().current());
    }

    @Test
    void givenDamagedHero_whenHealing_thenHitPointsIncrease() {
        hero.takeDamage(3);
        int damagedHitPoints = hero.getHitPoints().current();

        hero.heal(2);

        assertEquals(damagedHitPoints + 2,
                hero.getHitPoints().current());
    }

    @Test
    void givenDamagedHero_whenHealingExcessively_thenHitPointsAreFull() {
        hero.takeDamage(3);

        hero.heal(100);

        assertEquals(hero.getHitPoints().max(),
                hero.getHitPoints().current());
    }

    @Test
    void givenEnoughMagic_whenSpending_thenMagicPointsDecrease() {
        assertTrue(hero.spendMagic(4));

        assertEquals(6, hero.getMagicPoints().current());
    }

    @Test
    void givenInsufficientMagic_whenSpending_thenMagicRemainsUnchanged() {
        assertFalse(hero.spendMagic(11));

        assertEquals(10, hero.getMagicPoints().current());
    }

    @Test
    void givenNegativeMagicCost_whenSpending_thenMagicRemainsUnchanged() {
        assertFalse(hero.spendMagic(-1));

        assertEquals(10, hero.getMagicPoints().current());
    }

    @Test
    void givenDamagedHeroWithUsedMagic_whenResting_thenResourcesAreFull() {
        hero.takeDamage(3);
        hero.spendMagic(4);

        hero.rest();

        assertEquals(hero.getHitPoints().max(),
                hero.getHitPoints().current());

        assertEquals(hero.getMagicPoints().max(),
                hero.getMagicPoints().current());
    }

    @Test
    void givenHeroWithZeroHitPoints_whenChecking_thenIsIncapacitated() {
        hero.takeDamage(100);

        assertTrue(hero.isIncapacitated());
    }

    @Test
    void givenHeroWithPositiveHitPoints_whenChecking_thenIsNotIncapacitated() {
        hero.takeDamage(hero.getHitPoints().current() - 1);

        assertFalse(hero.isIncapacitated());
    }

    @Test
    void givenHero_whenChangingResources_thenIdentityRemainsUnchanged() {
        var initialId = hero.getId();

        hero.takeDamage(3);
        hero.spendMagic(4);
        hero.rest();

        assertEquals(initialId, hero.getId());
    }

    @Test
    void givenHero_whenChangingResources_thenOwnerRemainsUnchanged() {
        var initialOwner = hero.getOwnerId();

        hero.takeDamage(3);
        hero.spendMagic(4);
        hero.rest();

        assertEquals(initialOwner, hero.getOwnerId());
    }

    @Test
    void givenNewHero_whenGainingExperience_thenExperienceIncreases() {
        hero.gainExperience(100);

        assertEquals(100, hero.getExperience());
        assertEquals(1, hero.getLevel());
    }

    @Test
    void givenNewHero_whenReachingThreshold_thenLevelIncreases() {
        int levelsGained = hero.gainExperience(300);

        assertEquals(1, levelsGained);
        assertEquals(2, hero.getLevel());
        assertEquals(300, hero.getExperience());
    }

    @Test
    void givenNewHero_whenGainingEnoughExperience_thenMultipleLevelsAreGained() {
        int levelsGained = hero.gainExperience(2700);

        assertEquals(3, levelsGained);
        assertEquals(4, hero.getLevel());
    }

    @Test
    void givenHero_whenGainingLevel_thenMaximumHitPointsIncrease() {
        int initialMax = hero.getHitPoints().max();

        hero.gainExperience(300);

        assertTrue(hero.getHitPoints().max() > initialMax);
    }

    @Test
    void givenHero_whenGainingExcessiveExperience_thenLevelIsLimitedToFive() {
        hero.gainExperience(10000);

        assertEquals(5, hero.getLevel());
    }

    @Test
    void givenHero_whenGainingNegativeExperience_thenThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> hero.gainExperience(-1));

        assertEquals(0, hero.getExperience());
        assertEquals(1, hero.getLevel());
    }

}

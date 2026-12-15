package epic.domain.hero.entity;

import epic.domain.hero.ability.Abilities;
import epic.domain.hero.ability.Ability;
import epic.domain.hero.ability.AbilityScore;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.creation.InitialEquipment;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.progression.ExperienceProgression;
import epic.domain.hero.resource.HitPoints;
import epic.domain.hero.resource.MagicPoints;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HeroProgressionTest {

    private Hero hero(HeroClass heroClass, int constitution) {
        return new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Thorin"),
                Species.ELF,
                heroClass,
                new BaseAbilities(15, 12, constitution, 8, 10, 10)
        );
    }

    @Test
    void givenWarriorWithConstitution16_whenReachingLevel2_thenGainsNineMaxHitPoints() {
        Hero hero = hero(HeroClass.WARRIOR, 16);

        List<LevelGain> gains = hero.gainLevels(300);

        assertThat(gains).containsExactly(new LevelGain(2, 9));
        assertThat(hero.getHitPoints().max()).isEqualTo(24);
        assertThat(hero.getHitPoints().current()).isEqualTo(24);
    }

    @Test
    void givenWoundedHero_whenGainingLevel_thenCurrentHitPointsGrowByTheSameAmount() {
        Hero hero = hero(HeroClass.WARRIOR, 16);
        hero.takeDamage(5);

        hero.gainLevels(300);

        assertThat(hero.getHitPoints().max()).isEqualTo(24);
        assertThat(hero.getHitPoints().current()).isEqualTo(19);
    }

    @Test
    void givenVeryLowConstitution_whenGainingLevel_thenGainsAtLeastOneHitPoint() {
        Hero hero = hero(HeroClass.MAGE, 3);

        List<LevelGain> gains = hero.gainLevels(300);

        assertThat(gains.get(0).maxHitPointsGained()).isEqualTo(1);
    }

    @Test
    void givenNewHero_whenGainingEnoughExperience_thenEveryLevelIsReported() {
        Hero hero = hero(HeroClass.WARRIOR, 16);

        List<LevelGain> gains = hero.gainLevels(2700);

        assertThat(gains).hasSize(3);
        assertThat(gains.get(0).level()).isEqualTo(2);
        assertThat(gains.get(2).level()).isEqualTo(4);
        assertThat(hero.getLevel()).isEqualTo(4);
    }

    @Test
    void givenLevelFiveHero_whenGainingExperience_thenExperienceKeepsAccumulating() {
        Hero hero = hero(HeroClass.WARRIOR, 16);
        hero.gainLevels(6500);

        List<LevelGain> gains = hero.gainLevels(100);

        assertThat(gains).isEmpty();
        assertThat(hero.getLevel()).isEqualTo(5);
        assertThat(hero.getExperience()).isEqualTo(6600);
    }

    @Test
    void givenHero_whenGainingExperienceBelowThreshold_thenNoLevelIsGained() {
        Hero hero = hero(HeroClass.RANGER, 12);

        assertThat(hero.gainExperience(299)).isEqualTo(0);
        assertThat(hero.getLevel()).isEqualTo(1);
    }

    @Test
    void givenIncapacitatedHero_whenGainingLevel_thenMaxHitPointsGrowButHeroStaysAtZero() {
        Hero hero = hero(HeroClass.WARRIOR, 16);
        hero.takeDamage(hero.getHitPoints().max());

        hero.gainLevels(300);

        assertThat(hero.getHitPoints().max()).isEqualTo(24);
        assertThat(hero.getHitPoints().current()).isEqualTo(0);
        assertThat(hero.isIncapacitated()).isTrue();
    }

    @Test
    void thorinLevelsUpOnFirstEliminationAndGainsNineHitPoints() {
        Hero thorin = new HeroFactory().create(
                PlayerId.generate(),
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                new BaseAbilities(15, 12, 14, 8, 10, 10)
        );
        assertEquals(1, thorin.getLevel());
        assertEquals(0, thorin.getExperience());
        assertEquals(new HitPoints(15, 15), thorin.getHitPoints());

        int gained = thorin.awardEliminationExperience();
        assertEquals(300, gained);
        assertEquals(2, thorin.getLevel());
        assertEquals(300, thorin.getExperience());
        assertEquals(new HitPoints(24, 24), thorin.getHitPoints());

        thorin.awardEliminationExperience();
        assertEquals(2, thorin.getLevel());
        assertEquals(600, thorin.getExperience());
        assertEquals(new HitPoints(24, 24), thorin.getHitPoints());

        thorin.awardEliminationExperience();
        assertEquals(3, thorin.getLevel());
        assertEquals(900, thorin.getExperience());
        assertEquals(new HitPoints(33, 33), thorin.getHitPoints());
    }

    @Test
    void woundedHeroGainsSameCurrentAndMaxHitPointsOnLevelUp() {
        Hero wounded = new Hero(
                HeroId.generate(),
                PlayerId.generate(),
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                Species.DWARF.applyTo(new BaseAbilities(15, 12, 14, 8, 10, 10)),
                new HitPoints(10, 15),
                MagicPoints.full(0),
                new InitialEquipment("longsword", Optional.of("chain-mail")),
                ExperienceProgression.initial()
        );

        wounded.awardEliminationExperience();
        assertEquals(2, wounded.getLevel());
        assertEquals(new HitPoints(19, 24), wounded.getHitPoints());
    }

    @Test
    void enforcesMinimumOneHitPointGainAndLevelFiveCap() {
        Map<Ability, AbilityScore> lowConScores = new EnumMap<>(Ability.class);
        for (Ability ability : Ability.values()) {
            lowConScores.put(ability, new AbilityScore(10));
        }
        lowConScores.put(Ability.CONSTITUTION, new AbilityScore(2));

        Hero fragile = new Hero(
                HeroId.generate(),
                PlayerId.generate(),
                new HeroName("Fragile"),
                Species.HUMAN,
                HeroClass.MAGE,
                new Abilities(lowConScores),
                new HitPoints(2, 2),
                MagicPoints.full(10),
                new InitialEquipment("staff", Optional.empty()),
                ExperienceProgression.initial()
        );
        fragile.awardEliminationExperience();
        assertEquals(2, fragile.getLevel());
        assertEquals(new HitPoints(3, 3), fragile.getHitPoints());

        Hero maxHero = new Hero(
                HeroId.generate(),
                PlayerId.generate(),
                new HeroName("Legend"),
                Species.HUMAN,
                HeroClass.RANGER,
                Species.HUMAN.applyTo(new BaseAbilities(10, 14, 10, 10, 10, 10)),
                new HitPoints(30, 30),
                MagicPoints.full(0),
                new InitialEquipment("bow", Optional.of("leather-armor")),
                new ExperienceProgression(5, 6500)
        );
        maxHero.awardEliminationExperience();
        assertEquals(5, maxHero.getLevel());
        assertEquals(6800, maxHero.getExperience());
        assertEquals(new HitPoints(30, 30), maxHero.getHitPoints());
    }
}

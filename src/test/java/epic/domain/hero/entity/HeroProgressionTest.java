package epic.domain.hero.entity;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;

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
}

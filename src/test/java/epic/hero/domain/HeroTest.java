package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroBuilder.aHero;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anotherHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.anotherHeroName;

import org.junit.jupiter.api.Test;

class HeroTest {

    @Test
    void heroes_withTheSameId_areTheSameHero() {
        Hero hero = aHero().withId(aHeroId()).build();
        Hero sameHeroRenamed = aHero().withId(aHeroId()).withName(anotherHeroName()).build();

        assertThat(hero).isEqualTo(sameHeroRenamed);
        assertThat(hero.hashCode()).isEqualTo(sameHeroRenamed.hashCode());
    }

    @Test
    void heroes_withDifferentIds_areDifferentHeroes() {
        Hero hero = aHero().withId(aHeroId()).build();
        Hero other = aHero().withId(anotherHeroId()).build();

        assertThat(hero).isNotEqualTo(other);
    }

    @Test
    void weapon_ofAHeroWithoutEquipment_isEmpty() {
        Hero hero = aHero().withoutEquipment().build();

        assertThat(hero.weapon().isPresent()).isFalse();
        assertThat(hero.armor().isPresent()).isFalse();
    }
}

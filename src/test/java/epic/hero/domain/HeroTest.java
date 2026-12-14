package epic.hero.domain;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroBuilder.aHero;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anotherHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.anotherHeroName;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static epic.hero.domain.fixtures.PlayerIdFixture.anotherPlayerId;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class HeroTest {

    @Test
    void ensureOwnedBy_itsOwner_doesNothing() {
        Hero hero = aHero().ownedBy(aPlayerId()).build();

        assertDoesNotThrow(() -> hero.ensureOwnedBy(aPlayerId()));
    }

    @Test
    void ensureOwnedBy_anotherPlayer_isRefused() {
        Hero hero = aHero().ownedBy(aPlayerId()).build();

        assertThrows(HeroNotOwnedException.class, () -> hero.ensureOwnedBy(anotherPlayerId()));
    }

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

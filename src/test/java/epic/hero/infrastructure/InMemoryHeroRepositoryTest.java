package epic.hero.infrastructure;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroBuilder.aHero;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anotherHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.aHeroName;
import static epic.hero.domain.fixtures.HeroNameFixture.anotherHeroName;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static epic.hero.domain.fixtures.PlayerIdFixture.anotherPlayerId;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroId;
import epic.hero.domain.HeroName;
import epic.hero.domain.HeroNameTakenException;
import org.junit.jupiter.api.Test;

class InMemoryHeroRepositoryTest {

    private final InMemoryHeroRepository repository = new InMemoryHeroRepository();

    @Test
    void nextId_firstCall_isTheFirstSequentialId() {
        HeroId id = repository.nextId();

        assertThat(id).isEqualTo(new HeroId("h-1"));
    }

    @Test
    void nextId_calledTwice_givesDifferentIds() {
        HeroId first = repository.nextId();
        HeroId second = repository.nextId();

        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void nextId_whenTheSequentialIdIsAlreadyUsed_givesTheNextFreeOne() {
        repository.save(aHero().withId(new HeroId("h-1")).build());

        HeroId id = repository.nextId();

        assertThat(id).isEqualTo(new HeroId("h-2"));
    }

    @Test
    void save_nameUsedByAnotherPlayersHero_isRefused() {
        repository.save(aHero().withId(aHeroId()).ownedBy(aPlayerId()).withName(aHeroName()).build());
        Hero sameNameOtherPlayer =
                aHero().withId(anotherHeroId()).ownedBy(anotherPlayerId()).withName(aHeroName()).build();

        assertThrows(HeroNameTakenException.class, () -> repository.save(sameNameOtherPlayer));
    }

    @Test
    void save_nameUsedByAnotherHeroOfTheSamePlayer_isRefused() {
        repository.save(aHero().withId(aHeroId()).ownedBy(aPlayerId()).withName(aHeroName()).build());
        Hero sameNameSamePlayer =
                aHero().withId(anotherHeroId()).ownedBy(aPlayerId()).withName(aHeroName()).build();

        assertThrows(HeroNameTakenException.class, () -> repository.save(sameNameSamePlayer));
    }

    @Test
    void save_sameNameInAnotherCase_isRefused() {
        repository.save(aHero().withId(aHeroId()).withName(new HeroName("Thorin")).build());
        Hero otherCase = aHero().withId(anotherHeroId()).withName(new HeroName("THORIN")).build();

        assertThrows(HeroNameTakenException.class, () -> repository.save(otherCase));
    }

    @Test
    void save_sameNameWithAccentsInAnotherCase_isRefused() {
        repository.save(aHero().withId(aHeroId()).withName(new HeroName("Élodie")).build());
        Hero otherCase = aHero().withId(anotherHeroId()).withName(new HeroName("élodie")).build();

        assertThrows(HeroNameTakenException.class, () -> repository.save(otherCase));
    }

    @Test
    void save_differentNames_areBothAccepted() {
        repository.save(aHero().withId(aHeroId()).withName(aHeroName()).build());
        Hero otherName = aHero().withId(anotherHeroId()).withName(anotherHeroName()).build();

        assertDoesNotThrow(() -> repository.save(otherName));
    }

    @Test
    void save_theSameHeroAgain_isAccepted() {
        Hero hero = aHero().withId(aHeroId()).withName(aHeroName()).build();
        repository.save(hero);

        assertDoesNotThrow(() -> repository.save(hero));
    }

    @Test
    void save_aRefusedHero_doesNotReserveItsName() {
        repository.save(aHero().withId(aHeroId()).withName(aHeroName()).build());
        Hero refused = aHero().withId(anotherHeroId()).withName(aHeroName()).build();
        assertThrows(HeroNameTakenException.class, () -> repository.save(refused));
        Hero renamed = aHero().withId(anotherHeroId()).withName(anotherHeroName()).build();

        assertDoesNotThrow(() -> repository.save(renamed));
    }
}

package epic.hero.infrastructure;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroBuilder.aHero;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.aThirdHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anUnknownHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anotherHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.aHeroName;
import static epic.hero.domain.fixtures.HeroNameFixture.aThirdHeroName;
import static epic.hero.domain.fixtures.HeroNameFixture.anotherHeroName;
import static epic.hero.domain.fixtures.HitPointsFixture.woundedHitPoints;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static epic.hero.domain.fixtures.PlayerIdFixture.anotherPlayerId;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroId;
import epic.hero.domain.HeroName;
import epic.hero.domain.HeroNameTakenException;
import epic.hero.domain.HeroNotFoundException;
import java.util.List;
import java.util.Optional;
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

    @Test
    void findAllOwnedBy_playerWithoutHero_returnsAnEmptyList() {
        List<Hero> heroes = repository.findAllOwnedBy(aPlayerId());

        assertThat(heroes).isEmpty();
    }

    @Test
    void findAllOwnedBy_playerWithHeroes_returnsThemFromTheOldestToTheNewest() {
        Hero oldest = aHero().withId(aHeroId()).withName(aHeroName()).build();
        Hero middle = aHero().withId(anotherHeroId()).withName(anotherHeroName()).build();
        Hero newest = aHero().withId(aThirdHeroId()).withName(aThirdHeroName()).build();
        repository.save(oldest);
        repository.save(middle);
        repository.save(newest);

        List<Hero> heroes = repository.findAllOwnedBy(aPlayerId());

        assertThat(heroes).containsExactly(oldest, middle, newest).inOrder();
    }

    @Test
    void findAllOwnedBy_heroesOfSeveralPlayers_returnsOnlyThoseOfTheOwner() {
        Hero mine = aHero().withId(aHeroId()).ownedBy(aPlayerId()).withName(aHeroName()).build();
        Hero theirs = aHero().withId(anotherHeroId()).ownedBy(anotherPlayerId()).withName(anotherHeroName()).build();
        repository.save(mine);
        repository.save(theirs);

        List<Hero> heroes = repository.findAllOwnedBy(aPlayerId());

        assertThat(heroes).containsExactly(mine);
    }

    @Test
    void findAllOwnedBy_playerWhoseNeighbourHasHeroes_returnsAnEmptyList() {
        repository.save(aHero().withId(aHeroId()).ownedBy(anotherPlayerId()).build());

        List<Hero> heroes = repository.findAllOwnedBy(aPlayerId());

        assertThat(heroes).isEmpty();
    }

    @Test
    void findAllOwnedBy_aRefusedHero_isNotListed() {
        repository.save(aHero().withId(aHeroId()).withName(aHeroName()).build());
        Hero refused = aHero().withId(anotherHeroId()).withName(aHeroName()).build();
        assertThrows(HeroNameTakenException.class, () -> repository.save(refused));

        List<Hero> heroes = repository.findAllOwnedBy(aPlayerId());

        assertThat(heroes).hasSize(1);
    }

    @Test
    void findById_savedHero_returnsThatHero() {
        Hero saved = aHero().withId(aHeroId()).withName(aHeroName()).build();
        repository.save(saved);
        repository.save(aHero().withId(anotherHeroId()).withName(anotherHeroName()).build());

        Optional<Hero> found = repository.findById(aHeroId());

        assertThat(found.isPresent()).isTrue();
        assertThat(found.get()).isEqualTo(saved);
    }

    @Test
    void findById_unknownId_isEmpty() {
        repository.save(aHero().withId(aHeroId()).build());

        Optional<Hero> found = repository.findById(anUnknownHeroId());

        assertThat(found.isPresent()).isFalse();
    }

    @Test
    void findById_aRefusedHero_isEmpty() {
        repository.save(aHero().withId(aHeroId()).withName(aHeroName()).build());
        Hero refused = aHero().withId(anotherHeroId()).withName(aHeroName()).build();
        assertThrows(HeroNameTakenException.class, () -> repository.save(refused));

        Optional<Hero> found = repository.findById(anotherHeroId());

        assertThat(found.isPresent()).isFalse();
    }

    @Test
    void get_woundedHero_keepsItsCurrentHitPoints() {
        Hero wounded = aHero().withId(aHeroId()).withHitPoints(woundedHitPoints()).build();
        repository.save(wounded);

        Hero found = repository.get(aHeroId());

        assertThat(found.hitPoints()).isEqualTo(woundedHitPoints());
    }

    @Test
    void get_unknownId_isNotFound() {
        repository.save(aHero().withId(aHeroId()).build());

        assertThrows(HeroNotFoundException.class, () -> repository.get(anUnknownHeroId()));
    }
}

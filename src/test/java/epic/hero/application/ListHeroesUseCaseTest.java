package epic.hero.application;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroBuilder.aHero;
import static epic.hero.domain.fixtures.HeroIdFixture.HERO_ID;
import static epic.hero.domain.fixtures.HeroIdFixture.OTHER_HERO_ID;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anotherHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.HERO_NAME;
import static epic.hero.domain.fixtures.HeroNameFixture.OTHER_HERO_NAME;
import static epic.hero.domain.fixtures.HeroNameFixture.aHeroName;
import static epic.hero.domain.fixtures.HeroNameFixture.anotherHeroName;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroClass;
import epic.hero.domain.HeroRepository;
import epic.hero.domain.Species;
import java.util.List;
import org.junit.jupiter.api.Test;

class ListHeroesUseCaseTest {
    private final HeroRepository repository = mock(HeroRepository.class);
    private final ListHeroesUseCase useCase = new ListHeroesUseCase(repository, new HeroOutputAssembler());

    @Test
    void execute_playerWithHeroes_returnsASummaryOfEachHero() {
        Hero first = aHero().withId(aHeroId()).withName(aHeroName()).build();
        Hero second = aHero().withId(anotherHeroId()).withName(anotherHeroName())
                .ofSpecies(Species.ELF).ofClass(HeroClass.RANGER).build();
        when(repository.findAllOwnedBy(aPlayerId())).thenReturn(List.of(first, second));

        List<HeroSummaryOutput> summaries = useCase.execute(new ListHeroesQuery(aPlayerId()));

        assertThat(summaries).containsExactly(
                new HeroSummaryOutput(HERO_ID, HERO_NAME, "DWARF", "WARRIOR", 1),
                new HeroSummaryOutput(OTHER_HERO_ID, OTHER_HERO_NAME, "ELF", "RANGER", 1)).inOrder();
    }

    @Test
    void execute_playerWithoutHero_returnsAnEmptyList() {
        when(repository.findAllOwnedBy(aPlayerId())).thenReturn(List.of());

        List<HeroSummaryOutput> summaries = useCase.execute(new ListHeroesQuery(aPlayerId()));

        assertThat(summaries).isEmpty();
    }

    @Test
    void execute_asksTheRepositoryForTheHeroesOfTheCaller() {
        when(repository.findAllOwnedBy(aPlayerId())).thenReturn(List.of());

        useCase.execute(new ListHeroesQuery(aPlayerId()));

        verify(repository).findAllOwnedBy(aPlayerId());
    }
}

package epic.hero.application;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.domain.fixtures.HeroBuilder.aHero;
import static epic.hero.domain.fixtures.HeroIdFixture.HERO_ID;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anUnknownHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.HERO_NAME;
import static epic.hero.domain.fixtures.HitPointsFixture.MAX;
import static epic.hero.domain.fixtures.HitPointsFixture.WOUNDED_CURRENT;
import static epic.hero.domain.fixtures.HitPointsFixture.woundedHitPoints;
import static epic.hero.domain.fixtures.PlayerIdFixture.OTHER_PLAYER_ID;
import static epic.hero.domain.fixtures.PlayerIdFixture.PLAYER_ID;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static epic.hero.domain.fixtures.PlayerIdFixture.anotherPlayerId;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroNotFoundException;
import epic.hero.domain.HeroNotOwnedException;
import epic.hero.domain.HeroRepository;
import org.junit.jupiter.api.Test;

class GetHeroUseCaseTest {
    private final HeroRepository repository = mock(HeroRepository.class);
    private final GetHeroUseCase useCase = new GetHeroUseCase(repository, new HeroOutputAssembler());

    @Test
    void execute_heroOfTheCaller_returnsItsSheet() {
        Hero hero = aHero().withId(aHeroId()).ownedBy(aPlayerId()).build();
        when(repository.get(aHeroId())).thenReturn(hero);

        HeroOutput output = useCase.execute(new GetHeroQuery(aPlayerId(), aHeroId()));

        assertThat(output.id()).isEqualTo(HERO_ID);
        assertThat(output.playerId()).isEqualTo(PLAYER_ID);
        assertThat(output.name()).isEqualTo(HERO_NAME);
    }

    @Test
    void execute_woundedHero_keepsItsCurrentHitPoints() {
        Hero wounded = aHero().withId(aHeroId()).ownedBy(aPlayerId()).withHitPoints(woundedHitPoints()).build();
        when(repository.get(aHeroId())).thenReturn(wounded);

        HeroOutput output = useCase.execute(new GetHeroQuery(aPlayerId(), aHeroId()));

        assertThat(output.hitPoints().current()).isEqualTo(WOUNDED_CURRENT);
        assertThat(output.hitPoints().max()).isEqualTo(MAX);
    }

    @Test
    void execute_asksTheRepositoryForTheRequestedHero() {
        when(repository.get(aHeroId())).thenReturn(aHero().withId(aHeroId()).ownedBy(aPlayerId()).build());

        useCase.execute(new GetHeroQuery(aPlayerId(), aHeroId()));

        verify(repository).get(aHeroId());
    }

    @Test
    void execute_unknownHero_isNotFound() {
        when(repository.get(anUnknownHeroId())).thenThrow(new HeroNotFoundException(anUnknownHeroId()));

        assertThrows(
                HeroNotFoundException.class, () -> useCase.execute(new GetHeroQuery(aPlayerId(), anUnknownHeroId())));
    }

    @Test
    void execute_heroOfAnotherPlayer_isRefused() {
        Hero hero = aHero().withId(aHeroId()).ownedBy(anotherPlayerId()).build();
        when(repository.get(aHeroId())).thenReturn(hero);

        assertThrows(HeroNotOwnedException.class, () -> useCase.execute(new GetHeroQuery(aPlayerId(), aHeroId())));
    }

    @Test
    void execute_heroOfTheOtherPlayerSeenByItsOwner_isReturned() {
        Hero hero = aHero().withId(aHeroId()).ownedBy(anotherPlayerId()).build();
        when(repository.get(aHeroId())).thenReturn(hero);

        HeroOutput output = useCase.execute(new GetHeroQuery(anotherPlayerId(), aHeroId()));

        assertThat(output.playerId()).isEqualTo(OTHER_PLAYER_ID);
    }
}

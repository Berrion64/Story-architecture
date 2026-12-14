package epic.hero.application;

import static com.google.common.truth.Truth.assertThat;
import static epic.hero.application.fixtures.CreateHeroCommandBuilder.aCreateHeroCommand;
import static epic.hero.domain.fixtures.HeroClassFixture.OTHER_HERO_CLASS;
import static epic.hero.domain.fixtures.HeroIdFixture.HERO_ID;
import static epic.hero.domain.fixtures.HeroIdFixture.OTHER_HERO_ID;
import static epic.hero.domain.fixtures.HeroIdFixture.aHeroId;
import static epic.hero.domain.fixtures.HeroIdFixture.anotherHeroId;
import static epic.hero.domain.fixtures.HeroNameFixture.HERO_NAME;
import static epic.hero.domain.fixtures.HeroNameFixture.aHeroName;
import static epic.hero.domain.fixtures.PlayerIdFixture.PLAYER_ID;
import static epic.hero.domain.fixtures.PlayerIdFixture.anotherPlayerId;
import static epic.hero.domain.fixtures.SpeciesFixture.OTHER_SPECIES;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import epic.hero.domain.Hero;
import epic.hero.domain.HeroFactory;
import epic.hero.domain.HeroNameTakenException;
import epic.hero.domain.HeroRepository;
import epic.hero.domain.InvalidAbilityScoreException;
import epic.hero.domain.InvalidHeroNameException;
import epic.hero.domain.UnknownOptionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class CreateHeroUseCaseTest {

    private final HeroRepository repository = mock(HeroRepository.class);
    private final CreateHeroUseCase useCase =
            new CreateHeroUseCase(new HeroFactory(), repository, new HeroOutputAssembler());

    @BeforeEach
    void givenTheNextIdOfTheRepository() {
        when(repository.nextId()).thenReturn(aHeroId());
    }

    @Test
    void execute_validCommand_savesTheHero() {
        CreateHeroCommand command = aCreateHeroCommand().build();

        useCase.execute(command);

        ArgumentCaptor<Hero> saved = ArgumentCaptor.forClass(Hero.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().name()).isEqualTo(aHeroName());
    }

    @Test
    void execute_validCommand_savesAHeroOwnedByTheCaller() {
        CreateHeroCommand command = aCreateHeroCommand().ownedBy(anotherPlayerId()).build();

        useCase.execute(command);

        ArgumentCaptor<Hero> saved = ArgumentCaptor.forClass(Hero.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().ownerId()).isEqualTo(anotherPlayerId());
    }

    @Test
    void execute_validCommand_usesTheIdGivenByTheRepository() {
        CreateHeroCommand command = aCreateHeroCommand().build();

        HeroOutput output = useCase.execute(command);

        ArgumentCaptor<Hero> saved = ArgumentCaptor.forClass(Hero.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().id()).isEqualTo(aHeroId());
        assertThat(output.id()).isEqualTo(HERO_ID);
    }

    @Test
    void execute_validCommand_returnsTheSheetOfTheHero() {
        CreateHeroCommand command = aCreateHeroCommand().build();

        HeroOutput output = useCase.execute(command);

        assertThat(output.playerId()).isEqualTo(PLAYER_ID);
        assertThat(output.name()).isEqualTo(HERO_NAME);
        assertThat(output.level()).isEqualTo(1);
        assertThat(output.experience()).isEqualTo(0);
    }

    @Test
    void execute_otherSpeciesAndClass_createsAHeroOfThatSpeciesAndClass() {
        CreateHeroCommand command =
                aCreateHeroCommand().ofSpecies(OTHER_SPECIES).ofClass(OTHER_HERO_CLASS).build();

        HeroOutput output = useCase.execute(command);

        assertThat(output.species()).isEqualTo(OTHER_SPECIES);
        assertThat(output.heroClass()).isEqualTo(OTHER_HERO_CLASS);
    }

    @Test
    void execute_twice_createsTwoHeroesWithTheSuccessiveIdsOfTheRepository() {
        when(repository.nextId()).thenReturn(aHeroId(), anotherHeroId());
        CreateHeroCommand command = aCreateHeroCommand().build();

        HeroOutput first = useCase.execute(command);
        HeroOutput second = useCase.execute(command);

        assertThat(first.id()).isEqualTo(HERO_ID);
        assertThat(second.id()).isEqualTo(OTHER_HERO_ID);
    }

    @Test
    void execute_unknownSpecies_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withUnknownSpecies().build();

        assertThrows(UnknownOptionException.class, () -> useCase.execute(command));
        verify(repository, never()).save(any(Hero.class));
    }

    @Test
    void execute_unknownClass_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withUnknownClass().build();

        assertThrows(UnknownOptionException.class, () -> useCase.execute(command));
        verify(repository, never()).save(any(Hero.class));
    }

    @Test
    void execute_blankName_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withBlankName().build();

        assertThrows(InvalidHeroNameException.class, () -> useCase.execute(command));
        verify(repository, never()).save(any(Hero.class));
    }

    @Test
    void execute_invalidAbilityScore_isRefusedAndNothingIsSaved() {
        CreateHeroCommand command = aCreateHeroCommand().withInvalidStrength().build();

        assertThrows(InvalidAbilityScoreException.class, () -> useCase.execute(command));
        verify(repository, never()).save(any(Hero.class));
    }

    @Test
    void execute_nameAlreadyTaken_isRefused() {
        doThrow(new HeroNameTakenException(aHeroName())).when(repository).save(any(Hero.class));
        CreateHeroCommand command = aCreateHeroCommand().build();

        assertThrows(HeroNameTakenException.class, () -> useCase.execute(command));
    }
}

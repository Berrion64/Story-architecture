package epic.application.hero.consultation.sheet;

import epic.application.hero.consultation.HeroNotFoundException;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

class GetHeroSheetTest {

    private InMemoryHeroRepository heroes;
    private GetHeroSheet useCase;
    private PlayerId owner;
    private Hero thorin;

    @BeforeEach
    void setUp() {
        heroes = new InMemoryHeroRepository();
        useCase = new GetHeroSheet(heroes);
        owner = PlayerId.generate();
        thorin = new HeroFactory().create(
                owner,
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                new BaseAbilities(15, 12, 14, 8, 10, 10)
        );
        heroes.add(thorin);
    }

    @Test
    void givenOwnedHero_whenConsultingSheet_thenReturnsHero() {
        assertThat(useCase.execute(owner, thorin.getId().toString())).isSameInstanceAs(thorin);
    }

    @Test
    void givenWoundedHero_whenConsultingTwice_thenCurrentHitPointsAreKept() {
        thorin.takeDamage(4);

        useCase.execute(owner, thorin.getId().toString());

        assertThat(useCase.execute(owner, thorin.getId().toString()).getHitPoints().current()).isEqualTo(11);
    }

    @Test
    void givenHeroOfAnotherPlayer_whenConsultingSheet_thenForbidden() {
        PlayerId other = PlayerId.generate();

        Assertions.assertThrows(ForbiddenActionException.class,
                () -> useCase.execute(other, thorin.getId().toString()));
    }

    @Test
    void givenUnknownHero_whenConsultingSheet_thenNotFound() {
        Assertions.assertThrows(HeroNotFoundException.class,
                () -> useCase.execute(owner, HeroId.generate().toString()));
    }

    @Test
    void givenMalformedHeroId_whenConsultingSheet_thenNotFound() {
        Assertions.assertThrows(HeroNotFoundException.class, () -> useCase.execute(owner, "h-3"));
    }
}

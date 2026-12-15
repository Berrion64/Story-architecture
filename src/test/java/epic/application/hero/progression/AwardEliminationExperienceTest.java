package epic.application.hero.progression;

import epic.application.hero.consultation.details.GetHero;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.resource.HitPoints;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class AwardEliminationExperienceTest {

    @Test
    void awards300XpAndPersistsUpdatedHeroForConsultation() {
        System.out.println("[AwardEliminationExperienceTest] 1. Creation de Thorin dans HeroRepository");
        var repo = new InMemoryHeroRepository();
        var owner = PlayerId.generate();
        var thorin = new HeroFactory().create(
                owner,
                new HeroName("Thorin"),
                Species.DWARF,
                HeroClass.WARRIOR,
                new BaseAbilities(15, 12, 14, 8, 10, 10)
        );
        repo.add(thorin);

        var awardUseCase = new AwardEliminationExperience(repo);
        var getHero = new GetHero(repo);

        System.out.println("[AwardEliminationExperienceTest] 2. Attribution d'une elimination");
        var result = awardUseCase.execute(thorin.getId());
        assertEquals(300, result.experienceGained());
        assertEquals(2, result.level());
        assertEquals(300, result.totalExperience());
        assertEquals(new HitPoints(24, 24), result.hitPoints());

        var consulted = getHero.execute(owner, thorin.getId());
        assertEquals(2, consulted.getLevel());
        assertEquals(300, consulted.getExperience());
        assertEquals(new HitPoints(24, 24), consulted.getHitPoints());
        System.out.println("[AwardEliminationExperienceTest]    -> OK: fiche consultee a jour (lvl=2, xp=300, pv=24/24)");

        System.out.println("[AwardEliminationExperienceTest] 3. Rejet si attaquant inexistant");
        assertThrows(NoSuchElementException.class, () -> awardUseCase.execute(HeroId.generate()));
        System.out.println("[AwardEliminationExperienceTest]    -> OK: NoSuchElementException levee");
    }
}

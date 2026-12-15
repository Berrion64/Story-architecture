package epic.application.hero.progression;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;

import java.util.NoSuchElementException;
import java.util.Objects;

public final class AwardEliminationExperience {

    private final HeroRepository heroes;

    public AwardEliminationExperience(HeroRepository heroes) {
        this.heroes = Objects.requireNonNull(heroes);
    }

    public EliminationExperienceResult execute(HeroId attackerId) {
        Objects.requireNonNull(attackerId, "Attacker hero ID is required");
        Hero hero = heroes.findById(attackerId)
                .orElseThrow(() -> new NoSuchElementException("Hero not found"));

        int gained = hero.awardEliminationExperience();
        heroes.save(hero);
        return new EliminationExperienceResult(
                hero.getId(),
                gained,
                hero.getLevel(),
                hero.getExperience(),
                hero.getHitPoints()
        );
    }
}

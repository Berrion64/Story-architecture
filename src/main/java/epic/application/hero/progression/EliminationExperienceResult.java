package epic.application.hero.progression;

import epic.domain.hero.identity.HeroId;
import epic.domain.hero.resource.HitPoints;

public record EliminationExperienceResult(
        HeroId heroId,
        int experienceGained,
        int level,
        int totalExperience,
        HitPoints hitPoints
) {}

package epic.application.hero.creation;

import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;

public record CreateHeroCommand(
        PlayerId ownerId,
        String name,
        Species species,
        HeroClass heroClass,
        BaseAbilities abilities
) {}

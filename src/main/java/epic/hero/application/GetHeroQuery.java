package epic.hero.application;

import epic.hero.domain.HeroId;
import epic.hero.domain.PlayerId;

public record GetHeroQuery(PlayerId caller, HeroId heroId) {}

package epic.application.hero.consultation.sheet;

import epic.application.hero.consultation.HeroNotFoundException;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.identity.PlayerId;

public final class GetHeroSheet {

    private final HeroRepository heroes;

    public GetHeroSheet(HeroRepository heroes) {
        this.heroes = heroes;
    }

    public Hero execute(PlayerId caller, String heroId) {
        Hero hero = heroes.findById(parse(heroId))
                .orElseThrow(HeroNotFoundException::new);

        if (!hero.getOwnerId().equals(caller)) {
            throw new ForbiddenActionException("Cannot access another player's hero");
        }

        return hero;
    }

    private static HeroId parse(String heroId) {
        try {
            return HeroId.from(heroId);
        } catch (IllegalArgumentException invalid) {
            throw new HeroNotFoundException();
        }
    }
}

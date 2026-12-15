package epic.application.hero.access;

import epic.application.hero.consultation.HeroNotFoundException;
import epic.application.player.session.ForbiddenActionException;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.identity.PlayerId;

import java.util.Objects;

public final class OwnedHeroes {

    private final HeroRepository heroes;

    public OwnedHeroes(HeroRepository heroes) {
        this.heroes = Objects.requireNonNull(heroes);
    }

    public Hero of(PlayerId caller, String heroId) {
        Hero hero = heroes.findById(parse(heroId))
                .orElseThrow(HeroNotFoundException::new);

        if (!hero.getOwnerId().equals(caller)) {
            throw new ForbiddenActionException("Cannot act on another player's hero");
        }

        return hero;
    }

    private static HeroId parse(String heroId) {
        try {
            return HeroId.from(heroId);
        } catch (IllegalArgumentException | NullPointerException invalid) {
            throw new HeroNotFoundException();
        }
    }
}

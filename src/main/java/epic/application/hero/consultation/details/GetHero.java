package epic.application.hero.consultation.details;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.identity.PlayerId;

import java.util.NoSuchElementException;

public final class GetHero {

    private final HeroRepository heroes;

    public GetHero(HeroRepository heroes) {
        this.heroes = heroes;
    }

    public Hero execute(PlayerId owner, HeroId id) {
        return heroes.findById(id)
                .filter(hero -> hero.getOwnerId().equals(owner))
                .orElseThrow(() -> new NoSuchElementException("Hero not found"));
    }
}

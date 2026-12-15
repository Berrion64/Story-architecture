package epic.application.inventaire;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.HeroId;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.HerosIntrouvableException;

public final class RechercheHero {

    private final HeroRepository heroes;

    public RechercheHero(HeroRepository heroes) {
        this.heroes = heroes;
    }

    public Hero obtenir(String herosId) {
        HeroId id;

        try {
            id = HeroId.from(herosId);
        } catch (IllegalArgumentException e) {
            throw new HerosIntrouvableException(
                    HeroId.generate()
            );
        }

        return heroes.findById(id)
                .orElseThrow(() ->
                        new HerosIntrouvableException(id));
    }

}

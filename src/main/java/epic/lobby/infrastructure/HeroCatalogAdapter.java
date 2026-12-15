package epic.lobby.infrastructure;

import epic.domain.hero.repository.HeroRepository;
import epic.lobby.domain.HeroCatalog;
import epic.lobby.domain.HeroId;
import epic.lobby.domain.LobbyHero;
import epic.lobby.domain.PlayerId;

import java.util.Optional;

public final class HeroCatalogAdapter implements HeroCatalog {

    private final HeroRepository heroes;

    public HeroCatalogAdapter(HeroRepository heroes) {
        this.heroes = heroes;
    }

    @Override
    public Optional<LobbyHero> findById(HeroId heroId) {
        epic.domain.hero.identity.HeroId id;

        try {
            id = epic.domain.hero.identity.HeroId.from(heroId.value());
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }

        return heroes.findById(id)
                .map(hero -> new LobbyHero(
                        new HeroId(hero.getId().toString()),
                        hero.getName().value(),
                        new PlayerId(hero.getOwnerId().toString())
                ));
    }
}

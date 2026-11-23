package epic.lobby.infrastructure;

import epic.lobby.domain.HeroCatalog;
import epic.lobby.domain.HeroId;
import epic.lobby.domain.LobbyHero;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryHeroCatalog implements HeroCatalog {
    private final Map<HeroId, LobbyHero> heroes = new ConcurrentHashMap<>();

    public void add(LobbyHero hero) {
        heroes.put(hero.id(), hero);
    }

    @Override
    public Optional<LobbyHero> findById(HeroId heroId) {
        return Optional.ofNullable(heroes.get(heroId));
    }
}

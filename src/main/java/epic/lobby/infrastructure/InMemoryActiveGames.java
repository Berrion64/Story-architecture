package epic.lobby.infrastructure;

import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.HeroId;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryActiveGames implements ActiveGames {
    private final Set<HeroId> engagedHeroes = ConcurrentHashMap.newKeySet();

    public void engage(HeroId heroId) {
        engagedHeroes.add(heroId);
    }

    @Override
    public boolean isHeroInActiveGame(HeroId heroId) {
        return engagedHeroes.contains(heroId);
    }
}

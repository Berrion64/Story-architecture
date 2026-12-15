package epic.lobby.domain;

import java.util.Optional;

public interface HeroCatalog {

    Optional<LobbyHero> findById(HeroId heroId);

    default LobbyHero get(HeroId heroId) {
        return findById(heroId).orElseThrow(() -> new HeroNotFoundException(heroId));
    }
}

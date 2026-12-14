package epic.lobby.infrastructure;

import epic.domain.partie.DepotParties;
import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.HeroId;

import java.util.Objects;

public final class ActiveGamesAdapter implements ActiveGames {

    private final DepotParties parties;

    public ActiveGamesAdapter(DepotParties parties) {
        this.parties = Objects.requireNonNull(parties);
    }

    @Override
    public boolean isHeroInActiveGame(HeroId heroId) {
        return parties.trouverPartieDuHeros(heroId.value())
                .filter(partie -> !partie.estTerminee())
                .isPresent();
    }
}
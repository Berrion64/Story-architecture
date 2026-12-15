package epic.lobby.infrastructure;

import epic.domain.partie.DepotParties;
import epic.game.infrastructure.InMemoryGameRepository;
import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.HeroId;

import java.util.Objects;

public final class ActiveGamesAdapter implements ActiveGames {

    private final DepotParties parties;
    private final InMemoryGameRepository games;

    public ActiveGamesAdapter(DepotParties parties) {
        this(parties, new InMemoryGameRepository());
    }

    public ActiveGamesAdapter(
            DepotParties parties,
            InMemoryGameRepository games
    ) {
        this.parties = Objects.requireNonNull(parties);
        this.games = Objects.requireNonNull(games);
    }

    @Override
    public boolean isHeroInActiveGame(HeroId heroId) {
        return parties.trouverPartieDuHeros(heroId.value())
                .filter(partie -> !partie.estTerminee())
                .isPresent()
                || games.isHeroInActiveGame(heroId.value());
    }
}
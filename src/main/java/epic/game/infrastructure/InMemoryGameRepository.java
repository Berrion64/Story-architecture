package epic.game.infrastructure;

import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameRepository;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryGameRepository implements GameRepository {

    private final Map<GameId, Game> games = new ConcurrentHashMap<>();

    @Override
    public void save(Game game) {
        Objects.requireNonNull(game);
        games.put(game.id(), game);
    }

    @Override
    public Optional<Game> findById(GameId id) {
        return Optional.ofNullable(games.get(id));
    }

    @Override
    public Optional<Game> findByLobbyId(String lobbyId) {
        return games.values().stream()
                .filter(game -> game.lobbyId().equals(lobbyId))
                .findFirst();
    }

    public boolean isHeroInActiveGame(String heroId) {
        return games.values().stream()
                .anyMatch(game -> !game.isFinished()
                        && game.containsHero(heroId));
    }

    public boolean isHeroEliminatedInActiveGame(String heroId) {
        return games.values().stream()
                .anyMatch(game -> !game.isFinished()
                        && game.hasEliminated(heroId));
    }
}

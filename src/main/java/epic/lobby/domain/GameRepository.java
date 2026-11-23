package epic.lobby.domain;

import java.util.Optional;

public interface GameRepository {

    GameId nextId();

    void save(Game game);

    Optional<Game> findById(GameId id);
}

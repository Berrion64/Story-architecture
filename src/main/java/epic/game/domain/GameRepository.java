package epic.game.domain;

import java.util.Optional;

public interface GameRepository {

    void save(Game game);

    Optional<Game> findById(GameId id);

    Optional<Game> findByLobbyId(String lobbyId);
}

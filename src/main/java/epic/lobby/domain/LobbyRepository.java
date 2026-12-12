package epic.lobby.domain;

import java.util.List;
import java.util.Optional;

public interface LobbyRepository {

    Optional<Lobby> findById(LobbyId id);

    List<Lobby> findAll();

    void save(Lobby lobby);

    default Lobby get(LobbyId id) {
        return findById(id).orElseThrow(() -> new LobbyNotFoundException(id));
    }
}

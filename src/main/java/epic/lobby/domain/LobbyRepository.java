package epic.lobby.domain;

import java.util.Optional;

public interface LobbyRepository {

    Optional<Lobby> findById(LobbyId id);

    Optional<Lobby> findOpenLobbyOf(PlayerId player);

    LobbyId nextId();

    void save(Lobby lobby);

    default Lobby get(LobbyId id) {
        return findById(id).orElseThrow(() -> new LobbyNotFoundException(id));
    }
}

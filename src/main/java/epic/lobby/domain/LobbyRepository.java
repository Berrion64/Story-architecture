package epic.lobby.domain;

import java.util.List;
import java.util.Optional;

public interface LobbyRepository {

    Optional<Lobby> findById(LobbyId id);

    Optional<Lobby> findOpenLobbyOf(PlayerId player);

    List<Lobby> findJoinableLobbies();

    LobbyId nextId();

    void save(Lobby lobby);

    void delete(LobbyId id);

    default Lobby get(LobbyId id) {
        return findById(id)
                .orElseThrow(() -> new LobbyNotFoundException(id));
    }
}
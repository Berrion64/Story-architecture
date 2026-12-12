package epic.lobby.infrastructure;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLobbyRepository implements LobbyRepository {
    private final Map<LobbyId, Lobby> lobbies = new ConcurrentHashMap<>();

    @Override
    public Optional<Lobby> findById(LobbyId id) {
        return Optional.ofNullable(lobbies.get(id));
    }

    @Override
    public List<Lobby> findAll() {
        return List.copyOf(lobbies.values());
    }

    @Override
    public void save(Lobby lobby) {
        lobbies.put(lobby.id(), lobby);
    }
}

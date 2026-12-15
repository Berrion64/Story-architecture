package epic.lobby.infrastructure;

import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.PlayerId;
import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class InMemoryLobbyRepository implements LobbyRepository {
    private final Map<LobbyId, Lobby> lobbies = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Optional<Lobby> findById(LobbyId id) {
        return Optional.ofNullable(lobbies.get(id));
    }

    @Override
    public Optional<Lobby> findOpenLobbyOf(PlayerId player) {
        return lobbies.values().stream().filter(lobby -> lobby.isOpenWith(player)).findFirst();
    }

    @Override
    public LobbyId nextId() {
        LobbyId candidate;
        do {
            candidate = new LobbyId("l-" + sequence.incrementAndGet());
        } while (lobbies.containsKey(candidate));
        return candidate;
    }

    @Override
    public void save(Lobby lobby) {
        lobbies.put(lobby.id(), lobby);
    }

    @Override
    public void delete(LobbyId id) {
        lobbies.remove(id);
    }

    @Override
    public List<Lobby> findJoinableLobbies() {
        return lobbies.values().stream()
                .filter(Lobby::isJoinable)
                .sorted(Comparator.comparing(
                        lobby -> lobby.id().value()
                ))
                .toList();
    }

}

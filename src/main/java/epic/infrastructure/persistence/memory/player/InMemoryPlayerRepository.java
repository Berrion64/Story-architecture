package epic.infrastructure.persistence.memory.player;

import epic.domain.player.entity.Player;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.repository.PlayerRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryPlayerRepository implements PlayerRepository {

    private final Map<PlayerId, Player> players = new ConcurrentHashMap<>();

    @Override
    public void save(Player player) {
        players.put(player.getId(), player);
    }

    @Override
    public Optional<Player> findById(PlayerId id) {
        return Optional.ofNullable(players.get(id));
    }
}

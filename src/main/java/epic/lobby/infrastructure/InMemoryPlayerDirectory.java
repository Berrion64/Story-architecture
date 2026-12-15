package epic.lobby.infrastructure;

import epic.lobby.domain.PlayerDirectory;
import epic.lobby.domain.PlayerId;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPlayerDirectory implements PlayerDirectory {
    private final Map<PlayerId, String> pseudonyms = new ConcurrentHashMap<>();

    public void register(PlayerId playerId, String pseudonym) {
        pseudonyms.put(playerId, pseudonym);
    }

    @Override
    public Optional<String> findPseudonym(PlayerId playerId) {
        return Optional.ofNullable(pseudonyms.get(playerId));
    }
}

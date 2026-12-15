package epic.lobby.domain;

import java.util.Optional;

public interface PlayerDirectory {

    Optional<String> findPseudonym(PlayerId playerId);

    default String pseudonymOf(PlayerId playerId) {
        return findPseudonym(playerId).orElseThrow(() -> new PlayerNotFoundException(playerId));
    }
}

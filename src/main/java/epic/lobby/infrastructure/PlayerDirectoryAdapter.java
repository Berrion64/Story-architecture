package epic.lobby.infrastructure;

import epic.domain.player.repository.PlayerRepository;
import epic.lobby.domain.PlayerDirectory;
import epic.lobby.domain.PlayerId;

import java.util.Optional;

public final class PlayerDirectoryAdapter implements PlayerDirectory {

    private final PlayerRepository players;

    public PlayerDirectoryAdapter(PlayerRepository players) {
        this.players = players;
    }

    @Override
    public Optional<String> findPseudonym(PlayerId playerId) {
        epic.domain.player.identity.PlayerId id;

        try {
            id = epic.domain.player.identity.PlayerId.from(playerId.value());
        } catch (IllegalArgumentException exception) {
            return Optional.empty();
        }

        return players.findById(id)
                .map(player -> player.getPseudonym().value());
    }
}

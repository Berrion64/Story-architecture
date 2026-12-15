package epic.application.player.consultation;

import epic.application.player.session.ForbiddenActionException;
import epic.domain.player.entity.Player;
import epic.domain.player.identity.PlayerId;
import epic.domain.player.repository.PlayerRepository;

import java.util.Objects;

public final class GetPlayerProfile {

    private final PlayerRepository players;

    public GetPlayerProfile(PlayerRepository players) {
        this.players = Objects.requireNonNull(players);
    }

    public Player execute(PlayerId authenticatedPlayerId, PlayerId requestedPlayerId) {
        Objects.requireNonNull(authenticatedPlayerId, "Authenticated player ID is required");
        Objects.requireNonNull(requestedPlayerId, "Requested player ID is required");

        Player player = players.findById(requestedPlayerId)
                .orElseThrow(PlayerNotFoundException::new);

        if (!authenticatedPlayerId.equals(requestedPlayerId)) {
            throw new ForbiddenActionException("Cannot access another player's profile");
        }
        return player;
    }
}

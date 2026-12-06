package epic.api.player.mapper;

import epic.api.player.response.PlayerResponse;
import epic.domain.player.entity.Player;

public final class PlayerMapper {

    public PlayerResponse map(Player player) {
        return new PlayerResponse(
                player.getId().toString(),
                player.getPseudonym().value(),
                player.getEmail().value()
        );
    }
}

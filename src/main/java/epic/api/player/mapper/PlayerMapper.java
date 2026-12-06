package epic.api.player.mapper;

import epic.domain.player.entity.Player;
import epic.api.player.response.PlayerResponse;
public final class PlayerMapper { public PlayerResponse map(Player player){return new PlayerResponse(player.getId().toString(),player.getName().value());} }

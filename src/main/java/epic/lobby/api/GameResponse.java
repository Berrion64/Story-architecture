package epic.lobby.api;

import java.util.List;

public record GameResponse(String id, String lobbyId, List<GameHeroResponse> heroes) {}

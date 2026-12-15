package epic.lobby.api;

import java.util.List;

public record StartedGameResponse(
        String id,
        String lobbyId,
        List<Hero> heroes
) {
    public record Hero(
            String id,
            String name,
            String playerId
    ) {
    }
}
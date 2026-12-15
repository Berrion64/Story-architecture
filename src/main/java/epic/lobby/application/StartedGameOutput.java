package epic.lobby.application;

import java.util.List;

public record StartedGameOutput(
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
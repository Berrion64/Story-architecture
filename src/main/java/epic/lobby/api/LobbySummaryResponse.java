package epic.lobby.api;

public record LobbySummaryResponse(
        String id,
        String hostId,
        int playerCount,
        int maxPlayers
) {
}
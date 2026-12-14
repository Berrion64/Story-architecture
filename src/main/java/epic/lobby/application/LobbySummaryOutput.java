package epic.lobby.application;

public record LobbySummaryOutput(
        String id,
        String hostId,
        int playerCount,
        int maxPlayers
) {
}
package epic.game.application;

public record GetGameQuery(
        String gameId,
        String playerId
) {
}

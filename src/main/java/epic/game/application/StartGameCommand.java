package epic.game.application;

public record StartGameCommand(
        String lobbyId,
        String playerId
) {
}

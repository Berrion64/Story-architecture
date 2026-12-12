package epic.game.domain;

public class GameNotFoundException extends RuntimeException {

    public GameNotFoundException(GameId gameId) {
        super("Game not found: " + gameId.value());
    }
}

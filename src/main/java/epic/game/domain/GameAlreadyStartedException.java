package epic.game.domain;

public class GameAlreadyStartedException extends RuntimeException {

    public GameAlreadyStartedException(String lobbyId) {
        super("Game already started for lobby: " + lobbyId);
    }
}

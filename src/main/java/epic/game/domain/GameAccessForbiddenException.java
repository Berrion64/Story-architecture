package epic.game.domain;

public class GameAccessForbiddenException extends RuntimeException {

    public GameAccessForbiddenException() {
        super("Only participants can access the game");
    }
}

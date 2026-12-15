package epic.game.domain;

public class NotHostException extends RuntimeException {

    public NotHostException() {
        super("Only the host can start the game");
    }
}

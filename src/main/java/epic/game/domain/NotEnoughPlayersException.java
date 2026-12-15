package epic.game.domain;

public class NotEnoughPlayersException extends RuntimeException {

    public NotEnoughPlayersException() {
        super("At least two players are required to start a game");
    }
}

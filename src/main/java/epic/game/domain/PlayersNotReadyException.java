package epic.game.domain;

public class PlayersNotReadyException extends RuntimeException {

    public PlayersNotReadyException() {
        super("All players must select a hero before starting the game");
    }
}

package epic.lobby.domain;

public class GameAlreadyStartedException extends DomainException {
    private static final long serialVersionUID = 1L;

    public GameAlreadyStartedException() {
        super("La partie de ce lobby est déjà lancée.");
    }
}

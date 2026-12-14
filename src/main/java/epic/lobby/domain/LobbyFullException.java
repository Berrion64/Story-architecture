package epic.lobby.domain;

public class LobbyFullException extends DomainException {

    private static final long serialVersionUID = 1L;

    public LobbyFullException() {
        super("Le lobby est plein.");
    }
}
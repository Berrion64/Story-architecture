package epic.lobby.domain;

public class LobbyClosedException extends DomainException {

    private static final long serialVersionUID = 1L;

    public LobbyClosedException() {
        super("Le lobby est fermé.");
    }
}
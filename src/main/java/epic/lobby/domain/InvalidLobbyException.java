package epic.lobby.domain;

public class InvalidLobbyException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidLobbyException(String reason) {
        super("Lobby invalide : " + reason);
    }
}

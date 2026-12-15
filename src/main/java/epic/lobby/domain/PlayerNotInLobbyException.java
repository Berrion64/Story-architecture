package epic.lobby.domain;

public class PlayerNotInLobbyException extends DomainException {
    private static final long serialVersionUID = 1L;

    public PlayerNotInLobbyException(PlayerId playerId) {
        super("Le joueur " + playerId + " n'est pas membre de ce lobby.");
    }
}

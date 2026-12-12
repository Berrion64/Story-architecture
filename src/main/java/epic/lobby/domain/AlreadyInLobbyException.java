package epic.lobby.domain;

public class AlreadyInLobbyException extends DomainException {
    private static final long serialVersionUID = 1L;

    public AlreadyInLobbyException(PlayerId playerId, LobbyId lobbyId) {
        super("Le joueur " + playerId + " est déjà dans le lobby ouvert " + lobbyId + ".");
    }
}

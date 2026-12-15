package epic.game.domain;

public class LobbyNotFoundException extends RuntimeException {

    public LobbyNotFoundException(String lobbyId) {
        super("Lobby not found: " + lobbyId);
    }
}

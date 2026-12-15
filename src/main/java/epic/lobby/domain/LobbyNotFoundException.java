package epic.lobby.domain;

public class LobbyNotFoundException extends DomainException {
    private static final long serialVersionUID = 1L;

    public LobbyNotFoundException(LobbyId lobbyId) {
        super("Le lobby " + lobbyId + " est introuvable.");
    }
}

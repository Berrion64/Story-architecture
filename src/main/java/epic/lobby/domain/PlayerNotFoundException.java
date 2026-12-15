package epic.lobby.domain;

public class PlayerNotFoundException extends DomainException {
    private static final long serialVersionUID = 1L;

    public PlayerNotFoundException(PlayerId playerId) {
        super("Le joueur " + playerId + " est introuvable.");
    }
}

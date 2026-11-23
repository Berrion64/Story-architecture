package epic.lobby.domain;

public class NotHostException extends DomainException {
    private static final long serialVersionUID = 1L;

    public NotHostException(PlayerId playerId) {
        super("Seul l'hôte du lobby peut lancer la partie (" + playerId + " n'est pas l'hôte).");
    }
}

package epic.lobby.domain;

public class AlreadyMemberException extends DomainException {

    private static final long serialVersionUID = 1L;

    public AlreadyMemberException(PlayerId playerId) {
        super("Le joueur " + playerId
                + " est déjà membre de ce lobby.");
    }
}
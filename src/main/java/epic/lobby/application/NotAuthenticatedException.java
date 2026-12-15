package epic.lobby.application;

import epic.lobby.domain.DomainException;

public class NotAuthenticatedException extends DomainException {
    private static final long serialVersionUID = 1L;

    public NotAuthenticatedException() {
        super("Joueur non authentifié.");
    }
}

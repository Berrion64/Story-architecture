package epic.lobby.application;

import epic.lobby.domain.DomainException;

public class ActingForAnotherPlayerException extends DomainException {
    private static final long serialVersionUID = 1L;

    public ActingForAnotherPlayerException() {
        super("Un joueur ne peut sélectionner un héros que pour lui-même.");
    }
}

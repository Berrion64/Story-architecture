package epic.lobby.domain;

public class PlayersNotReadyException extends DomainException {

    private static final long serialVersionUID = 1L;

    public PlayersNotReadyException() {
        super("Tous les joueurs doivent sélectionner un héros.");
    }
}
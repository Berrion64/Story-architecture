package epic.lobby.domain;

public class PlayersNotReadyException extends DomainException {
    private static final long serialVersionUID = 1L;

    public PlayersNotReadyException() {
        super("Chaque membre du lobby doit avoir sélectionné un héros avant le lancement.");
    }
}

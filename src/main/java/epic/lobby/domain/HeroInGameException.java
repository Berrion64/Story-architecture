package epic.lobby.domain;

public class HeroInGameException extends DomainException {
    private static final long serialVersionUID = 1L;

    public HeroInGameException(HeroId heroId) {
        super("Le héros " + heroId + " est déjà engagé dans une partie en cours.");
    }
}

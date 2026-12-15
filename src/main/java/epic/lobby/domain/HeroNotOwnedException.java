package epic.lobby.domain;

public class HeroNotOwnedException extends DomainException {
    private static final long serialVersionUID = 1L;

    public HeroNotOwnedException(HeroId heroId) {
        super("Le héros " + heroId + " appartient à un autre joueur.");
    }
}

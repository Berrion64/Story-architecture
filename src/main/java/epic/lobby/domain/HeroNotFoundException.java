package epic.lobby.domain;

public class HeroNotFoundException extends DomainException {
    private static final long serialVersionUID = 1L;

    public HeroNotFoundException(HeroId heroId) {
        super("Le héros " + heroId + " est introuvable.");
    }
}

package epic.hero.domain;

public class HeroNotOwnedException extends DomainException {
    private static final long serialVersionUID = 1L;

    public HeroNotOwnedException() {
        super("Ce héros appartient à un autre joueur.");
    }
}

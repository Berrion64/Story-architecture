package epic.hero.domain;

public class HeroNotFoundException extends DomainException {
    private static final long serialVersionUID = 1L;

    public HeroNotFoundException(HeroId id) {
        super("Aucun héros ne porte l'identifiant « " + id + " ».");
    }
}

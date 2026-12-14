package epic.hero.domain;

public class HeroNameTakenException extends DomainException {
    private static final long serialVersionUID = 1L;

    public HeroNameTakenException(HeroName name) {
        super("Le nom « " + name.value() + " » est déjà utilisé par un autre héros.");
    }
}

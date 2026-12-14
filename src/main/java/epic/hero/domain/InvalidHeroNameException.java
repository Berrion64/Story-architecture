package epic.hero.domain;

public class InvalidHeroNameException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidHeroNameException(String name) {
        super("Le nom « " + name + " » est invalide : de " + HeroName.MINIMUM_LENGTH + " à "
                + HeroName.MAXIMUM_LENGTH + " caractères, uniquement des lettres et des espaces, "
                + "sans espace au début ni à la fin.");
    }
}

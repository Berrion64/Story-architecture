package epic.hero.domain;

public class InvalidExperienceException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidExperienceException(int value) {
        super("L'expérience ne peut pas être négative (valeur : " + value + ").");
    }
}

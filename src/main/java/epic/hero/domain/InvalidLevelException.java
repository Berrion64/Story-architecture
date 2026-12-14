package epic.hero.domain;

public class InvalidLevelException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidLevelException(int value, int minimum) {
        super("Le niveau est d'au moins " + minimum + " (valeur : " + value + ").");
    }
}

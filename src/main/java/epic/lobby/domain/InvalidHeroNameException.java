package epic.lobby.domain;

public class InvalidHeroNameException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidHeroNameException() {
        super("Le nom du héros est requis.");
    }
}

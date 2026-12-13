package epic.lobby.domain;

public class InvalidIdentifierException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidIdentifierException(String name) {
        super("L'identifiant « " + name + " » est requis");
    }
}

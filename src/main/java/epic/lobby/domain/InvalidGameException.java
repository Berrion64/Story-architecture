package epic.lobby.domain;

public class InvalidGameException extends DomainException {
    private static final long serialVersionUID = 1L;

    public InvalidGameException(String reason) {
        super("Partie invalide : " + reason);
    }
}

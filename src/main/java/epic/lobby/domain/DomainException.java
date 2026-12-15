package epic.lobby.domain;

public abstract class DomainException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    protected DomainException(String description) {
        super(description);
    }
}

package epic.domain.player.repository;

public final class DuplicatePseudonymException extends RuntimeException {

    public DuplicatePseudonymException() {
        super("Pseudonym is already taken");
    }
}

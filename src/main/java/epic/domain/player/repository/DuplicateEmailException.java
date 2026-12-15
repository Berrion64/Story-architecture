package epic.domain.player.repository;

public final class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException() {
        super("Email is already taken");
    }
}

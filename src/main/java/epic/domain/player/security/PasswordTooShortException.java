package epic.domain.player.security;

public final class PasswordTooShortException extends RuntimeException {

    public PasswordTooShortException() {
        super("Password must contain at least 8 characters");
    }
}

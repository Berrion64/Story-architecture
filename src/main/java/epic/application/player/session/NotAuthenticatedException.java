package epic.application.player.session;

public final class NotAuthenticatedException extends RuntimeException {

    public NotAuthenticatedException() {
        super("Authentication required");
    }
}

package epic.lobby.domain;

public class NotHostException extends DomainException {

    private static final long serialVersionUID = 1L;

    public NotHostException() {
        super("Seul l'hôte peut lancer la partie.");
    }
}
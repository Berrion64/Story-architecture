package epic.lobby.domain;

public interface EventLog {

    void logEvent(GameId gameId, String message);
}

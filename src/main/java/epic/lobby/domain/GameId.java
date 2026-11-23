package epic.lobby.domain;

public record GameId(String value) {

    public GameId {
        Identifiers.require(value, "gameId");
    }

    @Override public String toString() { return value; }
}

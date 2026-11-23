package epic.lobby.domain;

public record PlayerId(String value) {

    public PlayerId {
        Identifiers.require(value, "playerId");
    }

    @Override public String toString() { return value; }
}

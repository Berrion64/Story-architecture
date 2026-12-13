package epic.lobby.domain;

public record LobbyId(String value) {

    public LobbyId {
        Identifiers.require(value, "lobbyId");
    }

    @Override public String toString() { return value; }
}

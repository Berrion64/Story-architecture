package epic.lobby.domain;

public record HeroId(String value) {

    public HeroId {
        Identifiers.require(value, "heroId");
    }

    @Override public String toString() { return value; }
}

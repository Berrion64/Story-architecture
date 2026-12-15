package epic.lobby.domain;

public record LobbyHero(HeroId id, String name, PlayerId ownerId) {

    public LobbyHero {
        if (id == null || ownerId == null) {
            throw new InvalidIdentifierException(id == null ? "heroId" : "ownerId");
        }
        if (name == null || name.isBlank()) {
            throw new InvalidHeroNameException();
        }
    }

    public boolean isOwnedBy(PlayerId player) {
        return ownerId.equals(player);
    }
}

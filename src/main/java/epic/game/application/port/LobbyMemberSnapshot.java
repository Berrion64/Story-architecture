package epic.game.application.port;

public record LobbyMemberSnapshot(
        String playerId,
        String selectedHeroId
) {

    public boolean hasSelectedHero() {
        return selectedHeroId != null
                && !selectedHeroId.isBlank();
    }
}

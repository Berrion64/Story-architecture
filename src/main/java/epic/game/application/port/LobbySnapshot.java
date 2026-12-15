package epic.game.application.port;

import java.util.List;

public record LobbySnapshot(
        String id,
        String hostPlayerId,
        boolean gameStarted,
        List<LobbyMemberSnapshot> members
) {

    public LobbySnapshot {
        members = List.copyOf(members);
    }

    public boolean isHostedBy(String playerId) {
        return hostPlayerId.equals(playerId);
    }

    public boolean areAllPlayersReady() {
        return members.stream()
                .allMatch(LobbyMemberSnapshot::hasSelectedHero);
    }

    public int playerCount() {
        return members.size();
    }
}

package epic.game.application;

public record GameParticipantOutput(
        String id,
        String name,
        String playerId,
        int level,
        HitPointsOutput hitPoints
) {
}

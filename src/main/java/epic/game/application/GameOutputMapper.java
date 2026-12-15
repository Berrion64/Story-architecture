package epic.game.application;

import epic.game.domain.Game;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;

public class GameOutputMapper {

    public GameOutput toOutput(Game game) {
        return new GameOutput(
                game.id().value(),
                game.lobbyId(),
                game.mode().name(),
                game.state().name(),
                game.winnerHeroId(),
                game.participants().stream()
                        .map(this::toParticipantOutput)
                        .toList()
        );
    }

    private GameParticipantOutput toParticipantOutput(
            GameParticipant participant
    ) {
        return new GameParticipantOutput(
                participant.heroId(),
                participant.name(),
                participant.playerId(),
                participant.level(),
                toHitPointsOutput(participant.hitPoints())
        );
    }

    private HitPointsOutput toHitPointsOutput(HitPoints hitPoints) {
        return new HitPointsOutput(
                hitPoints.current(),
                hitPoints.max()
        );
    }
}

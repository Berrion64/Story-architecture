package epic.game.application;

import java.util.List;

public record GameOutput(
        String id,
        String lobbyId,
        String mode,
        String state,
        String winnerHeroId,
        List<GameParticipantOutput> heroes
) {

    public GameOutput {
        heroes = List.copyOf(heroes);
    }
}

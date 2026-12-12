package epic.game.application;

import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameRepository;
import epic.game.domain.GameNotFoundException;
import epic.game.domain.GameAccessForbiddenException;

public class GetGameUseCase {

    private final GameRepository gameRepository;
    private final GameOutputMapper outputMapper;

    public GetGameUseCase(
            GameRepository gameRepository,
            GameOutputMapper outputMapper
    ) {
        this.gameRepository = gameRepository;
        this.outputMapper = outputMapper;
    }

    public GameOutput execute(GetGameQuery query) {
        Game game = findGame(query.gameId());

        validateParticipant(game, query.playerId());

        return outputMapper.toOutput(game);
    }

    private Game findGame(String gameId) {
        GameId id = new GameId(gameId);

        return gameRepository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
    }

    private void validateParticipant(Game game, String playerId) {
        if (!game.containsPlayer(playerId)) {
            throw new GameAccessForbiddenException();
        }
    }
}

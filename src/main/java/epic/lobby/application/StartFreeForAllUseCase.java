package epic.lobby.application;

import epic.game.application.GameOutput;
import epic.game.application.GameOutputMapper;
import epic.game.application.StartGameCommand;
import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.PlayerId;

public final class StartFreeForAllUseCase {

    private final LobbyRepository lobbies;
    private final ActiveGames activeGames;
    private final epic.game.application.StartGameUseCase startGame;
    private final GameOutputMapper mapper = new GameOutputMapper();

    public StartFreeForAllUseCase(
            LobbyRepository lobbies,
            ActiveGames activeGames,
            epic.game.application.StartGameUseCase startGame
    ) {
        this.lobbies = lobbies;
        this.activeGames = activeGames;
        this.startGame = startGame;
    }

    public GameOutput execute(LobbyId lobbyId, PlayerId caller) {
        synchronized (lobbies) {
            var lobby = lobbies.get(lobbyId);
            lobby.prepareStart(caller, activeGames);

            var game = startGame.execute(
                    new StartGameCommand(
                            lobbyId.value(),
                            caller.value()
                    )
            );

            return mapper.toOutput(game);
        }
    }
}
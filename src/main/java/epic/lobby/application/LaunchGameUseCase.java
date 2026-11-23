package epic.lobby.application;

import epic.lobby.domain.EventLog;
import epic.lobby.domain.Game;
import epic.lobby.domain.GameRepository;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyHero;
import epic.lobby.domain.LobbyRepository;

import java.util.List;

public class LaunchGameUseCase {
    private final LobbyRepository lobbies;
    private final GameRepository games;
    private final EventLog eventLog;

    public LaunchGameUseCase(LobbyRepository lobbies, GameRepository games, EventLog eventLog) {
        this.lobbies = lobbies;
        this.games = games;
        this.eventLog = eventLog;
    }

    public GameOutput execute(LaunchGameCommand command) {
        Lobby lobby = lobbies.get(command.lobbyId());
        List<LobbyHero> party = lobby.start(command.caller());
        Game game = Game.launch(games.nextId(), lobby.id(), party);
        games.save(game);
        lobbies.save(lobby);
        eventLog.logEvent(game.id(), "La partie commence avec " + game.heroNames() + ".");
        return GameOutput.from(game);
    }
}

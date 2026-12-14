package epic.lobby.application;

import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyHero;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyRepository;
import epic.lobby.domain.PlayerId;

import java.util.List;

public class StartGameUseCase {

    private final LobbyRepository lobbies;
    private final ActiveGames activeGames;
    private final GameCreator games;

    public StartGameUseCase(
            LobbyRepository lobbies,
            ActiveGames activeGames,
            GameCreator games
    ) {
        this.lobbies = lobbies;
        this.activeGames = activeGames;
        this.games = games;
    }

    public StartedGameOutput execute(
            LobbyId lobbyId,
            PlayerId caller
    ) {
        synchronized (lobbies) {
            Lobby lobby = lobbies.get(lobbyId);

            List<LobbyHero> heroes =
                    lobby.prepareStart(caller, activeGames);

            String gameId = games.create(heroes);

            lobby.markStarted();

            lobbies.save(lobby);

            return new StartedGameOutput(
                    gameId,
                    lobbyId.value(),
                    heroes.stream()
                            .map(hero -> new StartedGameOutput.Hero(
                                    hero.id().value(),
                                    hero.name(),
                                    hero.ownerId().value()
                            ))
                            .toList()
            );
        }
    }
}
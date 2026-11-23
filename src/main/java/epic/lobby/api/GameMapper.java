package epic.lobby.api;

import epic.lobby.application.GameOutput;
import epic.lobby.application.LaunchGameCommand;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.PlayerId;

import java.net.URI;

final class GameMapper {
    private GameMapper() {}

    static LaunchGameCommand toCommand(String lobbyId, PlayerId caller) {
        return new LaunchGameCommand(new LobbyId(lobbyId), caller);
    }

    static GameResponse toResponse(GameOutput output) {
        return new GameResponse(output.id(), output.lobbyId(), output.heroes().stream()
                .map(hero -> new GameHeroResponse(hero.id(), hero.name(), hero.playerId()))
                .toList());
    }

    static URI locationOf(GameOutput output) {
        return URI.create("/games/" + output.id());
    }
}

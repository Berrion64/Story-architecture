package epic.lobby.application;

import epic.lobby.domain.Game;

import java.util.List;

public record GameOutput(String id, String lobbyId, List<GameHeroOutput> heroes) {

    public static GameOutput from(Game game) {
        return new GameOutput(game.id().value(), game.lobbyId().value(), game.heroes().stream()
                .map(hero -> new GameHeroOutput(hero.id().value(), hero.name(), hero.ownerId().value()))
                .toList());
    }
}

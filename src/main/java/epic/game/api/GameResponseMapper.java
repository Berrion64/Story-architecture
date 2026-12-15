package epic.game.api;

import epic.game.application.GameOutput;
import epic.game.application.GameParticipantOutput;
import epic.game.application.HitPointsOutput;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

public class GameResponseMapper {

    public JsonObject toResponse(GameOutput output) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("id", output.id())
                .add("lobbyId", output.lobbyId())
                .add("mode", output.mode())
                .add("state", output.state());

        if (output.winnerHeroId() == null) {
            builder.addNull("winnerHeroId");
        } else {
            builder.add("winnerHeroId", output.winnerHeroId());
        }

        JsonArrayBuilder heroes = Json.createArrayBuilder();

        output.heroes().forEach(
                hero -> heroes.add(toHeroResponse(hero))
        );

        return builder.add("heroes", heroes).build();
    }

    private JsonObject toHeroResponse(GameParticipantOutput hero) {
        return Json.createObjectBuilder()
                .add("id", hero.id())
                .add("name", hero.name())
                .add("playerId", hero.playerId())
                .add("level", hero.level())
                .add("hitPoints", toHitPointsResponse(hero.hitPoints()))
                .build();
    }

    private JsonObject toHitPointsResponse(HitPointsOutput hitPoints) {
        return Json.createObjectBuilder()
                .add("current", hitPoints.current())
                .add("max", hitPoints.max())
                .build();
    }
}

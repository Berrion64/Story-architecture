package epic.game.api;

import epic.game.application.GameOutput;
import epic.game.application.GameParticipantOutput;
import epic.game.application.HitPointsOutput;

import jakarta.json.JsonArray;
import jakarta.json.JsonObject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.google.common.truth.Truth.assertThat;

class GameResponseMapperTest {

    private GameResponseMapper mapper;
    private GameOutput output;
    private GameParticipantOutput firstHero;
    private GameParticipantOutput secondHero;

    @BeforeEach
    void setUp() {
        mapper = new GameResponseMapper();

        firstHero = new GameParticipantOutput(
                "h-1",
                "Thorin",
                "p-1",
                2,
                new HitPointsOutput(24, 24)
        );

        secondHero = new GameParticipantOutput(
                "h-2",
                "Eldrin",
                "p-2",
                1,
                new HitPointsOutput(10, 10)
        );

        output = new GameOutput(
                "g-1",
                "l-1",
                "FREE_FOR_ALL",
                "IN_PROGRESS",
                null,
                List.of(firstHero, secondHero)
        );
    }

    @Test
    void givenGameOutput_whenMapping_thenReturnsGameId() {
        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("id")).isEqualTo("g-1");
    }

    @Test
    void givenGameOutput_whenMapping_thenReturnsLobbyId() {
        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("lobbyId")).isEqualTo("l-1");
    }

    @Test
    void givenGameOutput_whenMapping_thenReturnsMode() {
        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("mode"))
                .isEqualTo("FREE_FOR_ALL");
    }

    @Test
    void givenGameInProgress_whenMapping_thenReturnsState() {
        JsonObject response = mapper.toResponse(output);

        assertThat(response.getString("state"))
                .isEqualTo("IN_PROGRESS");
    }

    @Test
    void givenGameWithoutWinner_whenMapping_thenReturnsExplicitNull() {
        JsonObject response = mapper.toResponse(output);

        assertThat(response.containsKey("winnerHeroId")).isTrue();
        assertThat(response.isNull("winnerHeroId")).isTrue();
    }

    @Test
    void givenTwoHeroes_whenMapping_thenReturnsTwoHeroes() {
        JsonObject response = mapper.toResponse(output);

        JsonArray heroes = response.getJsonArray("heroes");

        assertThat(heroes.size()).isEqualTo(2);
    }

    @Test
    void givenFirstHero_whenMapping_thenReturnsHeroProperties() {
        JsonObject response = mapper.toResponse(output);

        JsonObject hero = response.getJsonArray("heroes")
                .getJsonObject(0);

        assertThat(hero.getString("id")).isEqualTo("h-1");
        assertThat(hero.getString("name")).isEqualTo("Thorin");
        assertThat(hero.getString("playerId")).isEqualTo("p-1");
        assertThat(hero.getInt("level")).isEqualTo(2);
    }

    @Test
    void givenSecondHero_whenMapping_thenReturnsHeroProperties() {
        JsonObject response = mapper.toResponse(output);

        JsonObject hero = response.getJsonArray("heroes")
                .getJsonObject(1);

        assertThat(hero.getString("id")).isEqualTo("h-2");
        assertThat(hero.getString("name")).isEqualTo("Eldrin");
        assertThat(hero.getString("playerId")).isEqualTo("p-2");
        assertThat(hero.getInt("level")).isEqualTo(1);
    }

    @Test
    void givenHeroesWithHitPoints_whenMapping_thenReturnsHitPoints() {
        JsonObject response = mapper.toResponse(output);

        JsonArray heroes = response.getJsonArray("heroes");

        JsonObject firstHitPoints = heroes.getJsonObject(0)
                .getJsonObject("hitPoints");

        JsonObject secondHitPoints = heroes.getJsonObject(1)
                .getJsonObject("hitPoints");

        assertThat(firstHitPoints.getInt("current")).isEqualTo(24);
        assertThat(firstHitPoints.getInt("max")).isEqualTo(24);

        assertThat(secondHitPoints.getInt("current")).isEqualTo(10);
        assertThat(secondHitPoints.getInt("max")).isEqualTo(10);
    }

    @Test
    void givenGameOutput_whenMapping_thenContainsOnlyExpectedProperties() {
        JsonObject response = mapper.toResponse(output);

        assertThat(response.keySet()).containsExactly(
                "id",
                "lobbyId",
                "mode",
                "state",
                "winnerHeroId",
                "heroes"
        );
    }

    @Test
    void givenHeroOutput_whenMapping_thenContainsOnlyExpectedProperties() {
        JsonObject response = mapper.toResponse(output);

        JsonObject hero = response.getJsonArray("heroes")
                .getJsonObject(0);

        assertThat(hero.keySet()).containsExactly(
                "id",
                "name",
                "playerId",
                "level",
                "hitPoints"
        );
    }

    @Test
    void givenHitPointsOutput_whenMapping_thenContainsOnlyExpectedProperties() {
        JsonObject response = mapper.toResponse(output);

        JsonObject hitPoints = response.getJsonArray("heroes")
                .getJsonObject(0)
                .getJsonObject("hitPoints");

        assertThat(hitPoints.keySet()).containsExactly(
                "current",
                "max"
        );
    }

    @Test
    void givenFinishedGameOutput_whenMapping_thenReturnsWinner() {
        GameOutput finishedGame = new GameOutput(
                "g-1",
                "l-1",
                "FREE_FOR_ALL",
                "FINISHED",
                "h-1",
                List.of(firstHero, secondHero)
        );

        JsonObject response = mapper.toResponse(finishedGame);

        assertThat(response.getString("state"))
                .isEqualTo("FINISHED");

        assertThat(response.getString("winnerHeroId"))
                .isEqualTo("h-1");
    }

    @Test
    void givenInjuredHeroOutput_whenMapping_thenPreservesCurrentHitPoints() {
        GameParticipantOutput injuredHero =
                new GameParticipantOutput(
                        "h-1",
                        "Thorin",
                        "p-1",
                        2,
                        new HitPointsOutput(5, 24)
                );

        GameOutput injuredGame = new GameOutput(
                "g-1",
                "l-1",
                "FREE_FOR_ALL",
                "IN_PROGRESS",
                null,
                List.of(injuredHero, secondHero)
        );

        JsonObject response = mapper.toResponse(injuredGame);

        JsonObject hitPoints = response.getJsonArray("heroes")
                .getJsonObject(0)
                .getJsonObject("hitPoints");

        assertThat(hitPoints.getInt("current")).isEqualTo(5);
        assertThat(hitPoints.getInt("max")).isEqualTo(24);
    }
}
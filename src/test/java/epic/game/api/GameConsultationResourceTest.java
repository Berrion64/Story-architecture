package epic.game.api;

import epic.game.application.GameOutput;
import epic.game.application.GameOutputMapper;
import epic.game.application.GetGameQuery;
import epic.game.application.GetGameUseCase;
import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;
import epic.game.domain.GameNotFoundException;
import epic.game.domain.GameAccessForbiddenException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.security.Principal;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.*;

class GameConsultationResourceTest extends JerseyTest {

    private static final String GAME_ID = "g-1";
    private static final String LOBBY_ID = "l-1";
    private static final String PLAYER_ID = "p-1";
    private static final String SECOND_PLAYER_ID = "p-2";
    private static final String ROUTE = "games/g-1";

    private GetGameUseCase getGameUseCase;

    @Override
    protected Application configure() {
        getGameUseCase = mock(GetGameUseCase.class);

        GameConsultationResource resource =
                new GameConsultationResource(
                        getGameUseCase,
                        new GameResponseMapper()
                );

        ResourceConfig config = new ResourceConfig();

        config.register(resource);
        config.register(GameNotFoundExceptionMapper.class);
        config.register(GameAccessForbiddenExceptionMapper.class);

        config.register((ContainerRequestFilter) request -> {
            String playerId = request.getHeaderString(
                    "X-Test-Player-Id"
            );

            request.setSecurityContext(new SecurityContext() {

                @Override
                public Principal getUserPrincipal() {
                    return playerId == null
                            ? null
                            : () -> playerId;
                }

                @Override
                public boolean isUserInRole(String role) {
                    return false;
                }

                @Override
                public boolean isSecure() {
                    return false;
                }

                @Override
                public String getAuthenticationScheme() {
                    return playerId == null ? null : "TEST";
                }
            });
        });

        return config;
    }

    @BeforeEach
    @Override
    public void setUp() throws Exception {
        super.setUp();
    }

    @AfterEach
    @Override
    public void tearDown() throws Exception {
        super.tearDown();
    }

    @Test
    void givenExistingGame_whenParticipantConsults_thenReturns200() {
        prepareSuccessfulConsultation(createGame());

        try (Response response = consultGame()) {
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    @Test
    void givenExistingGame_whenConsulting_thenReturnsJson() {
        prepareSuccessfulConsultation(createGame());

        try (Response response = consultGame()) {
            assertThat(response.getMediaType()
                    .isCompatible(MediaType.APPLICATION_JSON_TYPE))
                    .isTrue();
        }
    }

    @Test
    void givenExistingGame_whenConsulting_thenReturnsGameProperties() {
        prepareSuccessfulConsultation(createGame());

        try (Response response = consultGame()) {
            JsonObject json = readJson(response);

            assertThat(json.getString("id")).isEqualTo(GAME_ID);
            assertThat(json.getString("lobbyId")).isEqualTo(LOBBY_ID);
            assertThat(json.getString("mode")).isEqualTo("FREE_FOR_ALL");
            assertThat(json.getString("state")).isEqualTo("IN_PROGRESS");
        }
    }

    @Test
    void givenGameInProgress_whenConsulting_thenWinnerIsNull() {
        prepareSuccessfulConsultation(createGame());

        try (Response response = consultGame()) {
            JsonObject json = readJson(response);

            assertThat(json.isNull("winnerHeroId")).isTrue();
        }
    }

    @Test
    void givenExistingGame_whenConsulting_thenReturnsAllHeroes() {
        prepareSuccessfulConsultation(createGame());

        try (Response response = consultGame()) {
            JsonObject json = readJson(response);

            assertThat(json.getJsonArray("heroes")).hasSize(2);
        }
    }

    @Test
    void givenExistingGame_whenConsulting_thenReturnsPublicHeroProperties() {
        prepareSuccessfulConsultation(createGame());

        try (Response response = consultGame()) {
            JsonObject hero = readJson(response)
                    .getJsonArray("heroes")
                    .getJsonObject(0);

            assertThat(hero.getString("id")).isEqualTo("h-1");
            assertThat(hero.getString("name")).isEqualTo("Thorin");
            assertThat(hero.getString("playerId")).isEqualTo(PLAYER_ID);
            assertThat(hero.getInt("level")).isEqualTo(2);

            assertThat(hero.keySet()).containsExactly(
                    "id",
                    "name",
                    "playerId",
                    "level",
                    "hitPoints"
            );
        }
    }

    @Test
    void givenInjuredHero_whenConsulting_thenReturnsCurrentHitPoints() {
        Game game = createGame();
        game.applyDamage("h-2", 5);

        prepareSuccessfulConsultation(game);

        try (Response response = consultGame()) {
            JsonObject hitPoints = readJson(response)
                    .getJsonArray("heroes")
                    .getJsonObject(1)
                    .getJsonObject("hitPoints");

            assertThat(hitPoints.getInt("current")).isEqualTo(5);
            assertThat(hitPoints.getInt("max")).isEqualTo(10);
        }
    }

    @Test
    void givenFinishedGame_whenConsulting_thenReturnsFinishedState() {
        Game game = createGame();
        game.applyDamage("h-2", 10);

        prepareSuccessfulConsultation(game);

        try (Response response = consultGame()) {
            JsonObject json = readJson(response);

            assertThat(json.getString("state")).isEqualTo("FINISHED");
        }
    }

    @Test
    void givenFinishedGame_whenConsulting_thenReturnsWinner() {
        Game game = createGame();
        game.applyDamage("h-2", 10);

        prepareSuccessfulConsultation(game);

        try (Response response = consultGame()) {
            JsonObject json = readJson(response);

            assertThat(json.getString("winnerHeroId"))
                    .isEqualTo("h-1");
        }
    }

    @Test
    void givenFinishedGame_whenConsulting_thenAllHitPointsAreRestored() {
        Game game = createGame();

        game.applyDamage("h-1", 6);
        game.applyDamage("h-2", 10);

        prepareSuccessfulConsultation(game);

        try (Response response = consultGame()) {
            JsonObject json = readJson(response);

            JsonObject firstHeroHitPoints = json
                    .getJsonArray("heroes")
                    .getJsonObject(0)
                    .getJsonObject("hitPoints");

            JsonObject secondHeroHitPoints = json
                    .getJsonArray("heroes")
                    .getJsonObject(1)
                    .getJsonObject("hitPoints");

            assertThat(firstHeroHitPoints.getInt("current"))
                    .isEqualTo(24);

            assertThat(secondHeroHitPoints.getInt("current"))
                    .isEqualTo(10);
        }
    }

    @Test
    void givenAuthenticatedPlayer_whenConsulting_thenCallsUseCase() {
        prepareSuccessfulConsultation(createGame());

        try (Response response = consultGame()) {
            assertThat(response.getStatus()).isEqualTo(200);
        }

        verify(getGameUseCase).execute(
                new GetGameQuery(GAME_ID, PLAYER_ID)
        );
    }

    @Test
    void givenUnauthenticatedPlayer_whenConsulting_thenReturns401() {
        try (Response response = target(ROUTE)
                .request(MediaType.APPLICATION_JSON)
                .get()) {

            assertError(response, 401, "NOT_AUTHENTICATED");
        }

        verifyNoInteractions(getGameUseCase);
    }

    @Test
    void givenNonParticipant_whenConsulting_thenReturns403() {
        when(getGameUseCase.execute(
                new GetGameQuery(GAME_ID, PLAYER_ID)
        )).thenThrow(new GameAccessForbiddenException());

        try (Response response = consultGame()) {
            assertError(response, 403, "FORBIDDEN");
        }
    }

    @Test
    void givenUnknownGame_whenConsulting_thenReturns404() {
        when(getGameUseCase.execute(
                new GetGameQuery(GAME_ID, PLAYER_ID)
        )).thenThrow(
                new GameNotFoundException(new GameId(GAME_ID))
        );

        try (Response response = consultGame()) {
            assertError(response, 404, "GAME_NOT_FOUND");
        }
    }

    @Test
    void givenConsultationRoute_whenPosting_thenReturns405() {
        try (Response response = target(ROUTE)
                .request(MediaType.APPLICATION_JSON)
                .header("X-Test-Player-Id", PLAYER_ID)
                .post(Entity.text(""))) {

            assertThat(response.getStatus()).isEqualTo(405);
        }

        verifyNoInteractions(getGameUseCase);
    }

    private Response consultGame() {
        return target(ROUTE)
                .request(MediaType.APPLICATION_JSON)
                .header("X-Test-Player-Id", PLAYER_ID)
                .get();
    }

    private void prepareSuccessfulConsultation(Game game) {
        GameOutput output = new GameOutputMapper().toOutput(game);

        when(getGameUseCase.execute(
                new GetGameQuery(GAME_ID, PLAYER_ID)
        )).thenReturn(output);
    }

    private Game createGame() {
        return new Game(
                new GameId(GAME_ID),
                LOBBY_ID,
                List.of(
                        new GameParticipant(
                                "h-1",
                                "Thorin",
                                PLAYER_ID,
                                2,
                                HitPoints.full(24)
                        ),
                        new GameParticipant(
                                "h-2",
                                "Eldrin",
                                SECOND_PLAYER_ID,
                                1,
                                HitPoints.full(10)
                        )
                )
        );
    }

    private JsonObject readJson(Response response) {
        String content = response.readEntity(String.class);

        try (var reader = Json.createReader(
                new StringReader(content)
        )) {
            return reader.readObject();
        }
    }

    private void assertError(
            Response response,
            int expectedStatus,
            String expectedError
    ) {
        assertThat(response.getStatus())
                .isEqualTo(expectedStatus);

        assertThat(response.getMediaType()
                .isCompatible(MediaType.APPLICATION_JSON_TYPE))
                .isTrue();

        JsonObject json = readJson(response);

        assertThat(json.keySet()).containsExactly(
                "error",
                "description"
        );

        assertThat(json.getString("error"))
                .isEqualTo(expectedError);

        assertThat(json.getString("description"))
                .isNotEmpty();
    }
}

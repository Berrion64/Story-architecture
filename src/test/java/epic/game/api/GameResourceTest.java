package epic.game.api;

import epic.game.application.GameOutputMapper;
import epic.game.application.StartGameCommand;
import epic.game.application.StartGameUseCase;
import epic.game.domain.Game;
import epic.game.domain.GameId;
import epic.game.domain.GameParticipant;
import epic.game.domain.HitPoints;
import epic.game.domain.NotHostException;
import epic.game.domain.LobbyNotFoundException;
import epic.game.domain.PlayersNotReadyException;
import epic.game.domain.GameAlreadyStartedException;
import epic.game.domain.NotEnoughPlayersException;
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.security.Principal;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.Mockito.*;

class GameResourceTest extends JerseyTest {

    private static final String LOBBY_ID = "l-1";
    private static final String PLAYER_ID = "p-1";
    private static final String GAME_ID = "g-1";
    private static final String ROUTE = "lobbies/l-1/game";

    private StartGameUseCase startGameUseCase;

    @Override
    protected Application configure() {
        startGameUseCase = mock(StartGameUseCase.class);

        GameResource resource = new GameResource(
                startGameUseCase,
                new GameOutputMapper(),
                new GameResponseMapper()
        );

        return new ResourceConfig()
                .register(resource)
                .register(NotHostExceptionMapper.class)
                .register(LobbyNotFoundExceptionMapper.class)
                .register(PlayersNotReadyExceptionMapper.class)
                .register(GameAlreadyStartedExceptionMapper.class)
                .register(NotEnoughPlayersExceptionMapper.class)
                .register((ContainerRequestFilter) request -> {
                    String playerId = request.getHeaderString(
                            "X-Test-Player-Id"
                    );

                    request.setSecurityContext(
                            createSecurityContext(playerId)
                    );
                });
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
    void givenAuthenticatedHost_whenStartingGame_thenReturnsCreated() {
        prepareSuccessfulStart();

        try (Response response = startGame()) {
            assertThat(response.getStatus()).isEqualTo(201);
        }
    }

    @Test
    void givenSuccessfulStart_whenStartingGame_thenReturnsLocation() {
        prepareSuccessfulStart();

        try (Response response = startGame()) {
            assertThat(response.getLocation()).isNotNull();

            assertThat(response.getLocation().getPath())
                    .isEqualTo("/games/g-1");
        }
    }

    @Test
    void givenSuccessfulStart_whenStartingGame_thenReturnsJson() {
        prepareSuccessfulStart();

        try (Response response = startGame()) {
            assertThat(response.getMediaType()
                    .isCompatible(MediaType.APPLICATION_JSON_TYPE))
                    .isTrue();
        }
    }

    @Test
    void givenSuccessfulStart_whenStartingGame_thenReturnsGameProperties() {
        prepareSuccessfulStart();

        try (Response response = startGame()) {
            JsonObject game = readJson(response);

            assertThat(game.getString("id")).isEqualTo(GAME_ID);
            assertThat(game.getString("lobbyId")).isEqualTo(LOBBY_ID);

            assertThat(game.getString("mode"))
                    .isEqualTo("FREE_FOR_ALL");

            assertThat(game.getString("state"))
                    .isEqualTo("IN_PROGRESS");

            assertThat(game.isNull("winnerHeroId")).isTrue();
        }
    }

    @Test
    void givenSuccessfulStart_whenStartingGame_thenReturnsSelectedHeroes() {
        prepareSuccessfulStart();

        try (Response response = startGame()) {
            JsonObject game = readJson(response);

            assertThat(game.getJsonArray("heroes").size())
                    .isEqualTo(2);

            JsonObject firstHero = game.getJsonArray("heroes")
                    .getJsonObject(0);

            JsonObject secondHero = game.getJsonArray("heroes")
                    .getJsonObject(1);

            assertThat(firstHero.getString("id")).isEqualTo("h-1");
            assertThat(firstHero.getString("playerId")).isEqualTo("p-1");

            assertThat(secondHero.getString("id")).isEqualTo("h-2");
            assertThat(secondHero.getString("playerId")).isEqualTo("p-2");
        }
    }

    @Test
    void givenSuccessfulStart_whenStartingGame_thenReturnsFullHitPoints() {
        prepareSuccessfulStart();

        try (Response response = startGame()) {
            JsonObject game = readJson(response);

            JsonObject firstHitPoints = game.getJsonArray("heroes")
                    .getJsonObject(0)
                    .getJsonObject("hitPoints");

            JsonObject secondHitPoints = game.getJsonArray("heroes")
                    .getJsonObject(1)
                    .getJsonObject("hitPoints");

            assertThat(firstHitPoints.getInt("current")).isEqualTo(24);
            assertThat(firstHitPoints.getInt("max")).isEqualTo(24);

            assertThat(secondHitPoints.getInt("current")).isEqualTo(10);
            assertThat(secondHitPoints.getInt("max")).isEqualTo(10);
        }
    }

    @Test
    void givenAuthenticatedPlayer_whenStartingGame_thenExecutesUseCase() {
        prepareSuccessfulStart();

        try (Response response = startGame()) {
            assertThat(response.getStatus()).isEqualTo(201);

            verify(startGameUseCase).execute(
                    new StartGameCommand(LOBBY_ID, PLAYER_ID)
            );
        }
    }

    @Test
    void givenUnauthenticatedPlayer_whenStartingGame_thenReturnsUnauthorized() {
        try (Response response = target(ROUTE)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.text(""))) {

            assertError(response, 401, "NOT_AUTHENTICATED");

            verifyNoInteractions(startGameUseCase);
        }
    }

    @Test
    void givenNonHostPlayer_whenStartingGame_thenReturnsForbidden() {
        when(startGameUseCase.execute(
                new StartGameCommand(LOBBY_ID, PLAYER_ID)
        )).thenThrow(new NotHostException());

        try (Response response = startGame()) {
            assertError(response, 403, "NOT_HOST");
        }
    }

    @Test
    void givenUnknownLobby_whenStartingGame_thenReturnsNotFound() {
        when(startGameUseCase.execute(
                new StartGameCommand(LOBBY_ID, PLAYER_ID)
        )).thenThrow(new LobbyNotFoundException(LOBBY_ID));

        try (Response response = startGame()) {
            assertError(response, 404, "LOBBY_NOT_FOUND");
        }
    }

    @Test
    void givenPlayersNotReady_whenStartingGame_thenReturnsConflict() {
        when(startGameUseCase.execute(
                new StartGameCommand(LOBBY_ID, PLAYER_ID)
        )).thenThrow(new PlayersNotReadyException());

        try (Response response = startGame()) {
            assertError(response, 409, "PLAYERS_NOT_READY");
        }
    }

    @Test
    void givenGameAlreadyStarted_whenStartingGame_thenReturnsConflict() {
        when(startGameUseCase.execute(
                new StartGameCommand(LOBBY_ID, PLAYER_ID)
        )).thenThrow(new GameAlreadyStartedException(LOBBY_ID));

        try (Response response = startGame()) {
            assertError(response, 409, "GAME_ALREADY_STARTED");
        }
    }

    @Test
    void givenGameRoute_whenUsingGet_thenReturnsMethodNotAllowed() {
        try (Response response = target(ROUTE)
                .request(MediaType.APPLICATION_JSON)
                .get()) {

            assertThat(response.getStatus()).isEqualTo(405);

            verifyNoInteractions(startGameUseCase);
        }
    }

    @Test
    void givenNotEnoughPlayers_whenStartingGame_thenReturns409() {
        when(startGameUseCase.execute(
                new StartGameCommand(LOBBY_ID, PLAYER_ID)
        )).thenThrow(new NotEnoughPlayersException());

        try (Response response = startGame()) {
            assertError(response, 409, "NOT_ENOUGH_PLAYERS");
        }
    }

    private Response startGame() {
        return target(ROUTE)
                .request(MediaType.APPLICATION_JSON)
                .header("X-Test-Player-Id", PLAYER_ID)
                .post(Entity.text(""));
    }

    private void prepareSuccessfulStart() {
        when(startGameUseCase.execute(
                new StartGameCommand(LOBBY_ID, PLAYER_ID)
        )).thenReturn(createGame());
    }

    private Game createGame() {
        GameParticipant firstParticipant = new GameParticipant(
                "h-1",
                "Thorin",
                "p-1",
                2,
                new HitPoints(5, 24)
        );

        GameParticipant secondParticipant = new GameParticipant(
                "h-2",
                "Eldrin",
                "p-2",
                1,
                new HitPoints(3, 10)
        );

        return new Game(
                new GameId(GAME_ID),
                LOBBY_ID,
                List.of(firstParticipant, secondParticipant)
        );
    }

    private JsonObject readJson(Response response) {
        String content = response.readEntity(String.class);

        try (var reader = Json.createReader(new StringReader(content))) {
            return reader.readObject();
        }
    }

    private void assertError(
            Response response,
            int expectedStatus,
            String expectedError
    ) {
        assertThat(response.getStatus()).isEqualTo(expectedStatus);

        assertThat(response.getMediaType()
                .isCompatible(MediaType.APPLICATION_JSON_TYPE))
                .isTrue();

        JsonObject error = readJson(response);

        assertThat(error.keySet())
                .containsExactly("error", "description");

        assertThat(error.getString("error"))
                .isEqualTo(expectedError);

        assertThat(error.getString("description"))
                .isNotEmpty();
    }

    private SecurityContext createSecurityContext(String playerId) {
        return new SecurityContext() {

            @Override
            public Principal getUserPrincipal() {
                return playerId == null ? null : () -> playerId;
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
        };
    }
}

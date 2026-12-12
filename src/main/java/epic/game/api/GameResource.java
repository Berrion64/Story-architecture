package epic.game.api;

import epic.game.application.GameOutput;
import epic.game.application.GameOutputMapper;
import epic.game.application.StartGameCommand;
import epic.game.application.StartGameUseCase;
import epic.game.domain.Game;

import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.net.URI;

@Path("/lobbies/{lobbyId}/game")
@Produces(MediaType.APPLICATION_JSON)
public class GameResource {

    private final StartGameUseCase startGameUseCase;
    private final GameOutputMapper outputMapper;
    private final GameResponseMapper responseMapper;

    @Inject
    public GameResource(
            StartGameUseCase startGameUseCase,
            GameOutputMapper outputMapper,
            GameResponseMapper responseMapper
    ) {
        this.startGameUseCase = startGameUseCase;
        this.outputMapper = outputMapper;
        this.responseMapper = responseMapper;
    }

    @POST
    public Response startGame(
            @PathParam("lobbyId") String lobbyId,
            @Context SecurityContext securityContext
    ) {
        if (securityContext == null
                || securityContext.getUserPrincipal() == null) {
            return notAuthenticated();
        }

        String playerId = securityContext
                .getUserPrincipal()
                .getName();

        StartGameCommand command =
                new StartGameCommand(lobbyId, playerId);

        Game game = startGameUseCase.execute(command);

        GameOutput output = outputMapper.toOutput(game);

        JsonObject response = responseMapper.toResponse(output);

        return Response.created(
                        URI.create("/games/" + output.id())
                )
                .entity(response.toString())
                .build();
    }

    private Response notAuthenticated() {
        JsonObject error = jakarta.json.Json.createObjectBuilder()
                .add("error", "NOT_AUTHENTICATED")
                .add("description", "Authentication is required")
                .build();

        return Response.status(Response.Status.UNAUTHORIZED)
                .entity(error.toString())
                .build();
    }
}

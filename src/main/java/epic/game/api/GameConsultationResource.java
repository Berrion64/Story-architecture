package epic.game.api;

import epic.game.application.GameOutput;
import epic.game.application.GetGameQuery;
import epic.game.application.GetGameUseCase;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

@Path("/games/{gameId}")
@Produces(MediaType.APPLICATION_JSON)
public class GameConsultationResource {

    private final GetGameUseCase getGameUseCase;
    private final GameResponseMapper responseMapper;

    @Inject
    public GameConsultationResource(
            GetGameUseCase getGameUseCase,
            GameResponseMapper responseMapper
    ) {
        this.getGameUseCase = getGameUseCase;
        this.responseMapper = responseMapper;
    }

    @GET
    public Response getGame(
            @PathParam("gameId") String gameId,
            @Context SecurityContext securityContext
    ) {
        if (securityContext == null
                || securityContext.getUserPrincipal() == null) {
            return notAuthenticated();
        }

        String playerId = securityContext
                .getUserPrincipal()
                .getName();

        GetGameQuery query = new GetGameQuery(
                gameId,
                playerId
        );

        GameOutput output = getGameUseCase.execute(query);

        JsonObject response = responseMapper.toResponse(output);

        return Response.ok(response.toString()).build();
    }

    private Response notAuthenticated() {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "NOT_AUTHENTICATED")
                .add("description", "Authentication is required")
                .build();

        return Response.status(Response.Status.UNAUTHORIZED)
                .entity(error.toString())
                .build();
    }
}

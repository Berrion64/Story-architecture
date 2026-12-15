package epic.game.api;

import epic.game.domain.GameAlreadyStartedException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GameAlreadyStartedExceptionMapper
        implements ExceptionMapper<GameAlreadyStartedException> {

    @Override
    public Response toResponse(GameAlreadyStartedException exception) {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "GAME_ALREADY_STARTED")
                .add("description", exception.getMessage())
                .build();

        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(error.toString())
                .build();
    }
}

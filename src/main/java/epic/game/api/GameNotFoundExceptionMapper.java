package epic.game.api;

import epic.game.domain.GameNotFoundException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class GameNotFoundExceptionMapper
        implements ExceptionMapper<GameNotFoundException> {

    @Override
    public Response toResponse(GameNotFoundException exception) {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "GAME_NOT_FOUND")
                .add("description", exception.getMessage())
                .build();

        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(error.toString())
                .build();
    }
}

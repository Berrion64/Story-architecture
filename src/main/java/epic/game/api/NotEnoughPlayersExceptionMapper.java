package epic.game.api;

import epic.game.domain.NotEnoughPlayersException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotEnoughPlayersExceptionMapper
        implements ExceptionMapper<NotEnoughPlayersException> {

    @Override
    public Response toResponse(NotEnoughPlayersException exception) {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "NOT_ENOUGH_PLAYERS")
                .add("description", exception.getMessage())
                .build();

        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(error.toString())
                .build();
    }
}

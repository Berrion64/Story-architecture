package epic.game.api;

import epic.game.domain.PlayersNotReadyException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class PlayersNotReadyExceptionMapper
        implements ExceptionMapper<PlayersNotReadyException> {

    @Override
    public Response toResponse(PlayersNotReadyException exception) {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "PLAYERS_NOT_READY")
                .add("description", exception.getMessage())
                .build();

        return Response.status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON)
                .entity(error.toString())
                .build();
    }
}

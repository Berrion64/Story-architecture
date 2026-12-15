package epic.game.api;

import epic.game.domain.LobbyNotFoundException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class LobbyNotFoundExceptionMapper
        implements ExceptionMapper<LobbyNotFoundException> {

    @Override
    public Response toResponse(LobbyNotFoundException exception) {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "LOBBY_NOT_FOUND")
                .add("description", exception.getMessage())
                .build();

        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(error.toString())
                .build();
    }
}

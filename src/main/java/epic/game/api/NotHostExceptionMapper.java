package epic.game.api;

import epic.game.domain.NotHostException;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class NotHostExceptionMapper
        implements ExceptionMapper<NotHostException> {

    @Override
    public Response toResponse(NotHostException exception) {
        JsonObject error = Json.createObjectBuilder()
                .add("error", "NOT_HOST")
                .add("description", exception.getMessage())
                .build();

        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(error.toString())
                .build();
    }
}
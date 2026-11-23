package epic.lobby.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public class MalformedJsonExceptionMapper implements ExceptionMapper<JsonProcessingException> {
    private static final ApiError INVALID_REQUEST = new ApiError(Response.Status.BAD_REQUEST, "INVALID_REQUEST");

    @Override
    public Response toResponse(JsonProcessingException exception) {
        return INVALID_REQUEST.toResponse("Le corps de la requête n'est pas un JSON valide.");
    }
}

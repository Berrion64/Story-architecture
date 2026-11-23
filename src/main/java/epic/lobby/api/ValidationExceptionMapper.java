package epic.lobby.api;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    private static final ApiError INVALID_REQUEST = new ApiError(Response.Status.BAD_REQUEST, "INVALID_REQUEST");

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        return INVALID_REQUEST.toResponse("Le champ « heroId » est requis.");
    }
}

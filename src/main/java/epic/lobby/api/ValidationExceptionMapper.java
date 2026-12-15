package epic.lobby.api;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import java.util.stream.Collectors;

public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    private static final ApiError INVALID_REQUEST =
            new ApiError(Response.Status.BAD_REQUEST, "INVALID_REQUEST");

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String description = exception.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .distinct()
                .sorted()
                .collect(Collectors.joining("; "));

        return INVALID_REQUEST.toResponse(description);
    }
}
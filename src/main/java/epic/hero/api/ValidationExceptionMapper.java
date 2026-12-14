package epic.hero.api;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.List;

public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {
    private static final ApiError INVALID_REQUEST = new ApiError(Response.Status.BAD_REQUEST, "INVALID_REQUEST");
    private static final String WHOLE_BODY = "corps de la requête";

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<String> fields = exception.getConstraintViolations().stream()
                .map(ValidationExceptionMapper::fieldOf)
                .distinct()
                .sorted()
                .toList();
        return INVALID_REQUEST.toResponse(
                "Requête invalide : champ absent ou valeur non permise (" + String.join(", ", fields) + ").");
    }

    private static String fieldOf(ConstraintViolation<?> violation) {
        List<String> names = new ArrayList<>();
        for (Path.Node node : violation.getPropertyPath()) {
            if (node.getKind() == ElementKind.PROPERTY) {
                names.add(node.getName());
            }
        }
        return names.isEmpty() ? WHOLE_BODY : String.join(".", names);
    }
}

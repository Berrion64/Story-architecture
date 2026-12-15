package epic.api.erreur;

import epic.domain.erreur.CodeErreur;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;

import java.util.stream.Collectors;

public class ValidationMapper implements ExceptionMapper<ConstraintViolationException> {
    private static final ApiError PARAMETRE_INVALIDE =
            new ApiError(Status.BAD_REQUEST, CodeErreur.PARAMETRE_INVALIDE.name());

    @Override
    public Response toResponse(ConstraintViolationException erreur) {
        String description = erreur.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .sorted()
                .collect(Collectors.joining(" "));
        return PARAMETRE_INVALIDE.versReponse(description);
    }
}

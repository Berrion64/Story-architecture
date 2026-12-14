package epic.lobby.api;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidationExceptionMapperTest {

    private final ValidationExceptionMapper mapper =
            new ValidationExceptionMapper();

    @Test
    void retourneUnStatut400() {
        Response response = convertir(
                violation("Le champ heroId est requis.")
        );

        assertEquals(400, response.getStatus());
    }

    @Test
    void utiliseLeMessageReelDeValidation() {
        Response response = convertir(
                violation("Le courriel est invalide.")
        );

        Response attendu = new ApiError(
                Response.Status.BAD_REQUEST,
                "INVALID_REQUEST"
        ).toResponse("Le courriel est invalide.");

        assertEquals(400, response.getStatus());
        assertEquals(attendu.getEntity(), response.getEntity());
    }

    @Test
    void rassembleLesMessagesDansUnOrdreDeterministe() {
        Response response = convertir(
                violation("Z - Champ invalide."),
                violation("A - Champ requis.")
        );

        Response attendu = new ApiError(
                Response.Status.BAD_REQUEST,
                "INVALID_REQUEST"
        ).toResponse("A - Champ requis.; Z - Champ invalide.");

        assertEquals(attendu.getEntity(), response.getEntity());
    }

    @Test
    void elimineLesMessagesEnDouble() {
        Response response = convertir(
                violation("Champ requis."),
                violation("Champ requis.")
        );

        Response attendu = new ApiError(
                Response.Status.BAD_REQUEST,
                "INVALID_REQUEST"
        ).toResponse("Champ requis.");

        assertEquals(attendu.getEntity(), response.getEntity());
    }

    private ConstraintViolation<?> violation(String message) {
        ConstraintViolation<?> violation =
                mock(ConstraintViolation.class);

        when(violation.getMessage()).thenReturn(message);

        return violation;
    }

    private Response convertir(ConstraintViolation<?>... violations) {
        return mapper.toResponse(
                new ConstraintViolationException(Set.of(violations))
        );
    }
}
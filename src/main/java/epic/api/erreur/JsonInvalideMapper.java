package epic.api.erreur;

import epic.domain.erreur.CodeErreur;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;

public class JsonInvalideMapper implements ExceptionMapper<JsonProcessingException> {
    private static final ApiError PARAMETRE_INVALIDE =
            new ApiError(Status.BAD_REQUEST, CodeErreur.PARAMETRE_INVALIDE.name());

    @Override
    public Response toResponse(JsonProcessingException erreur) {
        return PARAMETRE_INVALIDE.versReponse("Le corps de la requête n'est pas un JSON valide.");
    }
}

package epic.api.erreur;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

record ApiError(Response.StatusType statut, String code) {

    Response versReponse(String description) {
        return Response.status(statut)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse(code, description))
                .build();
    }
}

package epic.api.erreur;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.ext.ExceptionMapper;

import java.util.logging.Level;
import java.util.logging.Logger;

public class ErreurInattendueMapper implements ExceptionMapper<Exception> {
    private static final Logger LOG = Logger.getLogger("api");
    private static final ApiError ERREUR_INTERNE = new ApiError(Status.INTERNAL_SERVER_ERROR, "ERREUR_INTERNE");

    @Override
    public Response toResponse(Exception erreur) {
        if (erreur instanceof WebApplicationException rejetJersey) {
            return rejetJersey.getResponse();
        }
        LOG.log(Level.SEVERE, "Erreur inattendue", erreur);
        return ERREUR_INTERNE.versReponse("Une erreur interne est survenue.");
    }
}

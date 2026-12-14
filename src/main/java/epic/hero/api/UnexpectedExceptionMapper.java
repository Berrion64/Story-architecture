package epic.hero.api;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UnexpectedExceptionMapper implements ExceptionMapper<Exception> {
    private static final Logger LOG = Logger.getLogger("api");
    private static final ApiError INTERNAL_ERROR =
            new ApiError(Response.Status.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR");

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof WebApplicationException web) {
            return web.getResponse();
        }
        LOG.log(Level.SEVERE, "Erreur inattendue", exception);
        return INTERNAL_ERROR.toResponse("Une erreur inattendue est survenue.");
    }
}

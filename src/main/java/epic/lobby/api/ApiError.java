package epic.lobby.api;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

record ApiError(Response.StatusType status, String code) {

    Response toResponse(String description) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse(code, description))
                .build();
    }
}

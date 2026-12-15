package epic.api.session.resource;

import epic.api.session.request.LoginRequest;
import epic.api.session.response.SessionResponse;
import epic.application.player.session.Login;
import epic.application.player.session.LoginCommand;
import epic.application.player.session.SessionResult;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/sessions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class SessionResource {

    private final Login login;

    public SessionResource(Login login) {
        this.login = login;
    }

    @POST
    public Response login(LoginRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        SessionResult session = login.execute(new LoginCommand(request.email(), request.password()));
        return Response.status(Response.Status.CREATED)
                .entity(new SessionResponse(session.playerId().toString(), session.token()))
                .build();
    }
}

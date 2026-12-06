package epic.api.player.resource;

import epic.api.player.mapper.PlayerMapper;
import epic.api.player.request.CreatePlayerRequest;
import epic.api.player.response.PlayerResponse;
import epic.api.security.AuthenticationFilter;
import epic.application.player.consultation.GetPlayerProfile;
import epic.application.player.creation.CreatePlayer;
import epic.application.player.creation.CreatePlayerCommand;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.*;

@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class PlayerResource {

    private final CreatePlayer create;
    private final GetPlayerProfile getProfile;
    private final PlayerMapper mapper = new PlayerMapper();

    public PlayerResource(CreatePlayer create, GetPlayerProfile getProfile) {
        this.create = create;
        this.getProfile = getProfile;
    }

    @POST
    public Response create(CreatePlayerRequest request, @Context UriInfo uri) {
        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }
        var command = new CreatePlayerCommand(
                request.pseudonym(),
                request.email(),
                request.password()
        );
        var result = mapper.map(create.execute(command));
        var location = uri.getAbsolutePathBuilder().path(result.id()).build();
        return Response.created(location).entity(result).build();
    }

    @GET
    @Path("/{playerId}")
    public PlayerResponse getProfile(
            @PathParam("playerId") String playerId,
            @Context ContainerRequestContext requestContext
    ) {
        PlayerId authenticated = authenticatedPlayer(requestContext);
        PlayerId requested = PlayerId.from(playerId);
        return mapper.map(getProfile.execute(authenticated, requested));
    }

    private static PlayerId authenticatedPlayer(ContainerRequestContext requestContext) {
        Object property = requestContext.getProperty(AuthenticationFilter.AUTHENTICATED_PLAYER_ID);
        if (property instanceof PlayerId playerId) {
            return playerId;
        }
        throw new NotAuthenticatedException();
    }
}

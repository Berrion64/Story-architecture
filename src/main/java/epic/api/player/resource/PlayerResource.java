package epic.api.player.resource;

import epic.api.player.mapper.PlayerMapper;
import epic.api.player.request.CreatePlayerRequest;
import epic.application.player.creation.CreatePlayer;
import epic.application.player.creation.CreatePlayerCommand;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

@Path("/players")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class PlayerResource {

    private final CreatePlayer create;
    private final PlayerMapper mapper = new PlayerMapper();

    public PlayerResource(CreatePlayer create) {
        this.create = create;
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
}

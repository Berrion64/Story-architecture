package epic.api.player.resource;

import epic.api.player.mapper.PlayerMapper;
import epic.api.player.request.CreatePlayerRequest;
import epic.application.player.creation.CreatePlayer;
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
            throw new BadRequestException("Request required");
        }
        var result = mapper.map(create.execute(request.name()));
        var location = uri.getAbsolutePathBuilder().path(result.id()).build();
        return Response.created(location).entity(result).build();
    }
}

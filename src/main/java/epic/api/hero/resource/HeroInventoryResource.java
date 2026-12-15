package epic.api.hero.resource;

import epic.api.hero.mapper.HeroSheetMapper;
import epic.api.hero.request.InventoryItemRequest;
import epic.api.hero.response.HeroSheetResponse;
import epic.api.security.AuthenticatedPlayer;
import epic.application.hero.inventory.AddItemCommand;
import epic.application.hero.inventory.AddItemToInventory;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@Path("/heroes/{heroId}/inventory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class HeroInventoryResource {

    private final AddItemToInventory addItem;
    private final HeroSheetMapper mapper = new HeroSheetMapper();

    public HeroInventoryResource(AddItemToInventory addItem) {
        this.addItem = addItem;
    }

    @POST
    public Response add(
            @PathParam("heroId") String heroId,
            InventoryItemRequest request,
            @Context UriInfo uri,
            @Context ContainerRequestContext requestContext
    ) {
        var caller = AuthenticatedPlayer.required(requestContext);

        if (request == null || !request.hasEquipmentId()) {
            throw new BadRequestException("equipmentId is required");
        }

        HeroSheetResponse sheet = mapper.toSheet(
                addItem.execute(new AddItemCommand(caller, heroId, request.equipmentId()))
        );

        return Response.created(
                uri.getBaseUriBuilder().path("heroes").path(sheet.id()).build()
        ).entity(sheet).build();
    }
}

package epic.api.hero.resource;

import epic.api.hero.mapper.ItemUseMapper;
import epic.api.hero.request.ItemUseRequest;
import epic.api.hero.response.ItemUseResponse;
import epic.api.security.AuthenticatedPlayer;
import epic.application.hero.item.UseItem;
import epic.application.hero.item.UseItemCommand;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

@Path("/heroes/{heroId}/item-uses")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class HeroItemUseResource {

    private final UseItem useItem;
    private final ItemUseMapper mapper = new ItemUseMapper();

    public HeroItemUseResource(UseItem useItem) {
        this.useItem = useItem;
    }

    @POST
    public ItemUseResponse use(
            @PathParam("heroId") String heroId,
            ItemUseRequest request,
            @Context ContainerRequestContext requestContext
    ) {
        var caller = AuthenticatedPlayer.required(requestContext);

        if (request == null || !request.hasEquipmentId()) {
            throw new BadRequestException("equipmentId is required");
        }

        return mapper.toResponse(
                useItem.execute(new UseItemCommand(caller, heroId, request.equipmentId()))
        );
    }
}

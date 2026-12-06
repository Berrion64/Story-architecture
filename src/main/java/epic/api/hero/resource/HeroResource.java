package epic.api.hero.resource;

import epic.api.hero.mapper.HeroMapper;
import epic.api.hero.request.CreateHeroRequest;
import epic.api.hero.response.HeroResponse;
import epic.api.security.AuthenticationFilter;
import epic.application.hero.consultation.details.GetHero;
import epic.application.hero.consultation.list.ListHeroes;
import epic.application.hero.creation.CreateHero;
import epic.application.hero.creation.CreateHeroCommand;
import epic.application.player.session.ForbiddenActionException;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.identity.HeroId;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.*;

import java.util.List;

@Path("/players/{playerId}/heroes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class HeroResource {

    private final CreateHero create;
    private final ListHeroes list;
    private final GetHero get;
    private final HeroMapper mapper = new HeroMapper();

    public HeroResource(CreateHero create, ListHeroes list, GetHero get) {
        this.create = create;
        this.list = list;
        this.get = get;
    }

    @POST
    public Response create(
            @PathParam("playerId") String owner,
            CreateHeroRequest request,
            @Context UriInfo uri,
            @Context ContainerRequestContext requestContext
    ) {
        PlayerId ownerId = authorizeOwner(owner, requestContext);
        if (request == null
                || request.species() == null
                || request.heroClass() == null
                || request.strength() == null
                || request.dexterity() == null
                || request.constitution() == null
                || request.intelligence() == null
                || request.wisdom() == null
                || request.charisma() == null) {
            throw new BadRequestException("All hero fields are required");
        }

        var command = new CreateHeroCommand(
                ownerId,
                request.name(),
                request.species(),
                request.heroClass(),
                new BaseAbilities(
                        request.strength(),
                        request.dexterity(),
                        request.constitution(),
                        request.intelligence(),
                        request.wisdom(),
                        request.charisma()
                )
        );
        var result = mapper.map(create.execute(command));
        var location = uri.getAbsolutePathBuilder().path(result.id()).build();
        return Response.created(location).entity(result).build();
    }

    @GET
    public List<HeroResponse> list(
            @PathParam("playerId") String owner,
            @Context ContainerRequestContext requestContext
    ) {
        PlayerId ownerId = authorizeOwner(owner, requestContext);
        return list.execute(ownerId).stream()
                .map(mapper::map)
                .toList();
    }

    @GET
    @Path("/{heroId}")
    public HeroResponse get(
            @PathParam("playerId") String owner,
            @PathParam("heroId") String id,
            @Context ContainerRequestContext requestContext
    ) {
        PlayerId ownerId = authorizeOwner(owner, requestContext);
        return mapper.map(get.execute(ownerId, HeroId.from(id)));
    }

    private static PlayerId authorizeOwner(String owner, ContainerRequestContext requestContext) {
        Object property = requestContext.getProperty(AuthenticationFilter.AUTHENTICATED_PLAYER_ID);
        if (!(property instanceof PlayerId authenticated)) {
            throw new NotAuthenticatedException();
        }
        PlayerId requestedOwner = PlayerId.from(owner);
        if (!authenticated.equals(requestedOwner)) {
            throw new ForbiddenActionException("Cannot access another player's heroes");
        }
        return requestedOwner;
    }
}

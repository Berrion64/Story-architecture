package epic.api.hero.resource;

import epic.api.hero.mapper.HeroSheetMapper;
import epic.api.hero.request.HeroCreationRequest;
import epic.api.hero.response.HeroSheetResponse;
import epic.api.hero.response.HeroSummaryResponse;
import epic.api.security.AuthenticatedPlayer;
import epic.application.hero.consultation.list.ListHeroes;
import epic.application.hero.consultation.sheet.GetHeroSheet;
import epic.application.hero.creation.CreateHero;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import java.util.List;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public final class MyHeroesResource {

    private final CreateHero create;
    private final ListHeroes list;
    private final GetHeroSheet sheet;
    private final HeroSheetMapper mapper = new HeroSheetMapper();

    public MyHeroesResource(CreateHero create, ListHeroes list, GetHeroSheet sheet) {
        this.create = create;
        this.list = list;
        this.sheet = sheet;
    }

    @POST
    public Response create(
            HeroCreationRequest request,
            @Context UriInfo uri,
            @Context ContainerRequestContext requestContext
    ) {
        var owner = AuthenticatedPlayer.required(requestContext);

        if (request == null || !request.hasAllFields()) {
            throw new BadRequestException("All hero fields are required");
        }

        HeroSheetResponse created = mapper.toSheet(
                create.execute(mapper.toCommand(owner, request))
        );

        return Response.created(
                uri.getAbsolutePathBuilder().path(created.id()).build()
        ).entity(created).build();
    }

    @GET
    public List<HeroSummaryResponse> list(@Context ContainerRequestContext requestContext) {
        var owner = AuthenticatedPlayer.required(requestContext);

        return list.execute(owner).stream()
                .map(mapper::toSummary)
                .toList();
    }

    @GET
    @Path("/{heroId}")
    public HeroSheetResponse get(
            @PathParam("heroId") String heroId,
            @Context ContainerRequestContext requestContext
    ) {
        var caller = AuthenticatedPlayer.required(requestContext);

        return mapper.toSheet(sheet.execute(caller, heroId));
    }
}

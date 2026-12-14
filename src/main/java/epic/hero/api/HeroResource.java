package epic.hero.api;

import epic.hero.application.Authentication;
import epic.hero.application.CreateHeroUseCase;
import epic.hero.domain.PlayerId;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

@Path("/heroes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HeroResource {
    private final Authentication authentication;
    private final CreateHeroUseCase createHero;

    public HeroResource(Authentication authentication, CreateHeroUseCase createHero) {
        this.authentication = authentication;
        this.createHero = createHero;
    }

    @POST
    public Response createHero(@HeaderParam(HttpHeaders.AUTHORIZATION) String authorization,
                               @NotNull @Valid CreateHeroRequest request) {
        PlayerId owner = authentication.identify(authorization);
        HeroResponse hero = HeroMapper.toResponse(createHero.execute(HeroMapper.toCommand(owner, request)));
        return Response.created(UriBuilder.fromPath("/heroes/{heroId}").build(hero.id())).entity(hero).build();
    }
}

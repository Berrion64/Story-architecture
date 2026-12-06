package epic.api.hero.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import epic.application.hero.creation.*;
import epic.application.hero.consultation.list.ListHeroes;
import epic.application.hero.consultation.details.GetHero;
import epic.domain.hero.identity.HeroId;
import epic.domain.player.identity.PlayerId;
import epic.domain.hero.ability.BaseAbilities;
import epic.api.hero.request.CreateHeroRequest;
import epic.api.hero.mapper.HeroMapper;
import epic.api.hero.response.HeroResponse;
import java.util.List;
@Path("/players/{playerId}/heroes") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public final class HeroResource {
 private final CreateHero create; private final ListHeroes list; private final GetHero get; private final HeroMapper mapper=new HeroMapper();
 public HeroResource(CreateHero create,ListHeroes list,GetHero get){this.create=create;this.list=list;this.get=get;}
 @POST public Response create(@PathParam("playerId") String owner,CreateHeroRequest r,@Context UriInfo uri){if(r==null||r.species()==null||r.heroClass()==null||r.strength()==null||r.dexterity()==null||r.constitution()==null||r.intelligence()==null||r.wisdom()==null||r.charisma()==null) throw new BadRequestException("All hero fields are required"); var result=mapper.map(create.execute(new CreateHeroCommand(PlayerId.from(owner),r.name(),r.species(),r.heroClass(),new BaseAbilities(r.strength(),r.dexterity(),r.constitution(),r.intelligence(),r.wisdom(),r.charisma())))); return Response.created(uri.getAbsolutePathBuilder().path(result.id()).build()).entity(result).build();}
 @GET public List<HeroResponse> list(@PathParam("playerId") String owner){return list.execute(PlayerId.from(owner)).stream().map(mapper::map).toList();}
 @GET @Path("/{heroId}") public HeroResponse get(@PathParam("playerId") String owner,@PathParam("heroId") String id){return mapper.map(get.execute(PlayerId.from(owner),HeroId.from(id)));}
}

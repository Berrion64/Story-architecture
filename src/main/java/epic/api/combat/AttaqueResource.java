package epic.api.combat;
import epic.application.combat.AttaquerHeros; import jakarta.validation.Valid; import jakarta.ws.rs.*; import jakarta.ws.rs.core.MediaType;
@Path("/heroes/{heroId}/attacks") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
public final class AttaqueResource { private final AttaquerHeros useCase; public AttaqueResource(AttaquerHeros u){useCase=u;}
 @POST public AttaqueResponse attaquer(@PathParam("heroId") String id,@Valid AttaqueRequest req){return AttaqueResponse.de(useCase.executer(id,req.targetHeroId()));}
}

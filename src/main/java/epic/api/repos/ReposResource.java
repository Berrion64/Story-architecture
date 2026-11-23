package epic.api.repos;

import epic.application.repos.EffectuerRepos;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/parties/{partieId}/repos")
@Produces(MediaType.APPLICATION_JSON)
public class ReposResource {
    private final EffectuerRepos effectuer;

    public ReposResource(EffectuerRepos effectuer) {
        this.effectuer = effectuer;
    }

    @POST
    public List<EtatReposResponse> effectuer(@PathParam("partieId") String partieId) {
        return effectuer.executer(partieId).stream()
                .map(etat -> new EtatReposResponse(etat.herosId(), etat.herosNom(), etat.pvActuels(), etat.magieActuelle()))
                .toList();
    }
}

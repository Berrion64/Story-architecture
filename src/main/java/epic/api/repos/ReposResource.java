package epic.api.repos;

import epic.api.security.AuthenticationFilter;
import epic.application.partie.AutorisationPartie;
import epic.application.repos.EffectuerRepos;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.Objects;

@Path("/parties/{partieId}/repos")
@Produces(MediaType.APPLICATION_JSON)
public class ReposResource {

    private final EffectuerRepos effectuer;
    private final AutorisationPartie autorisation;

    public ReposResource(
            EffectuerRepos effectuer,
            AutorisationPartie autorisation
    ) {
        this.effectuer = Objects.requireNonNull(effectuer);
        this.autorisation = Objects.requireNonNull(autorisation);
    }

    @POST
    public List<EtatReposResponse> effectuer(
            @PathParam("partieId") String partieId,
            @Context ContainerRequestContext contexte
    ) {
        verifierAutorisation(partieId, contexte);

        return effectuer.executer(partieId)
                .stream()
                .map(etat -> new EtatReposResponse(
                        etat.herosId(),
                        etat.herosNom(),
                        etat.pvActuels(),
                        etat.magieActuelle()
                ))
                .toList();
    }

    private void verifierAutorisation(
            String partieId,
            ContainerRequestContext contexte
    ) {
        Object propriete = contexte.getProperty(
                AuthenticationFilter.AUTHENTICATED_PLAYER_ID
        );

        PlayerId joueurId =
                propriete instanceof PlayerId id ? id : null;

        autorisation.verifier(joueurId, partieId);
    }
}
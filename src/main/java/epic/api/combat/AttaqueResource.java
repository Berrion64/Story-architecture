package epic.api.combat;

import epic.api.security.AuthenticationFilter;
import epic.domain.player.identity.PlayerId;
import epic.application.combat.ModifierCombat;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

@Path("/heroes/{heroId}/attacks")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public final class AttaqueResource {
    private final ModifierCombat modifier;
    public AttaqueResource(ModifierCombat modifier) { this.modifier = modifier; }

    @POST
    public AttaqueResponse attaquer(
            @PathParam("heroId") String heroId,
            @Valid AttaqueRequest request,
            @Context ContainerRequestContext contexte
    ) {
        Object identifiant = contexte.getProperty(AuthenticationFilter.AUTHENTICATED_PLAYER_ID);
        PlayerId joueurId = identifiant instanceof PlayerId id ? id : null;
        return AttaqueResponse.de(modifier.attaquerHeros(heroId,
                request == null ? null : request.targetHeroId(), joueurId));
    }
}

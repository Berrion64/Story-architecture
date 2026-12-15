package epic.api.combat;

import epic.api.security.AuthenticationFilter;
import epic.application.combat.ConsulterCombat;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.Objects;

@Path("/games/{gameId}/combat")
@Produces(MediaType.APPLICATION_JSON)
public final class CombatResource {

    private final ConsulterCombat consulter;

    public CombatResource(ConsulterCombat consulter) {
        this.consulter = Objects.requireNonNull(consulter);
    }

    @GET
    public CombatResponse consulter(
            @PathParam("gameId") String partieId,
            @Context ContainerRequestContext contexte
    ) {
        return CombatMapper.convertir(
                consulter.executer(
                        partieId,
                        identifierJoueur(contexte)
                )
        );
    }

    private PlayerId identifierJoueur(
            ContainerRequestContext contexte
    ) {
        Object identifiant = contexte.getProperty(
                AuthenticationFilter.AUTHENTICATED_PLAYER_ID
        );

        return identifiant instanceof PlayerId joueur
                ? joueur
                : null;
    }
}
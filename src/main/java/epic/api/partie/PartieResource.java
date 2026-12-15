package epic.api.partie;

import epic.api.security.AuthenticationFilter;
import epic.application.partie.ConsulterPartie;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.Objects;

@Path("/games/{gameId}")
@Produces(MediaType.APPLICATION_JSON)
public class PartieResource {

    private final ConsulterPartie consulter;

    public PartieResource(ConsulterPartie consulter) {
        this.consulter = Objects.requireNonNull(consulter);
    }

    @GET
    public PartieResponse consulter(
            @PathParam("gameId") String gameId,
            @Context ContainerRequestContext contexte
    ) {
        Object propriete = contexte.getProperty(
                AuthenticationFilter.AUTHENTICATED_PLAYER_ID
        );

        PlayerId joueurId =
                propriete instanceof PlayerId id ? id : null;

        return PartieMapper.versReponse(
                consulter.executer(gameId, joueurId)
        );
    }
}
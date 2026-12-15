package epic.api.rencontre;

import epic.api.combat.CombatMapper;
import epic.api.combat.CombatResponse;
import epic.application.rencontre.ConsulterRencontres;
import epic.application.rencontre.DemarrerRencontre;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import epic.api.security.AuthenticationFilter;
import java.util.List;
import java.util.Objects;

@Path("/games/{gameId}/encounters")
@Produces(MediaType.APPLICATION_JSON)
public final class RencontreResource {

    private final ConsulterRencontres consulter;
    private final DemarrerRencontre demarrer;

    public RencontreResource(
            ConsulterRencontres consulter,
            DemarrerRencontre demarrer
    ) {
        this.consulter = Objects.requireNonNull(consulter);
        this.demarrer = Objects.requireNonNull(demarrer);
    }

    @GET
    public List<RencontreResponse> consulter(
            @PathParam("gameId") String partieId,
            @Context ContainerRequestContext contexte
    ) {
        return consulter.executer(
                        partieId,
                        identifierJoueur(contexte)
                )
                .stream()
                .map(RencontreMapper::convertir)
                .toList();
    }

    @POST
    @Path("/{encounterId}/combat")
    public Response demarrer(
            @PathParam("gameId") String partieId,
            @PathParam("encounterId") String rencontreId,
            @Context ContainerRequestContext contexte
    ) {
        CombatResponse response = CombatMapper.convertir(
                demarrer.executer(
                        partieId,
                        rencontreId,
                        identifierJoueur(contexte)
                )
        );

        return Response.status(Response.Status.CREATED)
                .entity(response)
                .build();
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
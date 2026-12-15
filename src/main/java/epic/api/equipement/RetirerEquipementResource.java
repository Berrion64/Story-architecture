package epic.api.equipement;

import epic.api.inventaire.InventaireMapper;
import epic.api.inventaire.InventaireResponse;
import epic.api.security.AuthenticationFilter;
import epic.application.inventaire.AutorisationInventaire;
import epic.application.inventaire.ConsulterInventaire;
import epic.application.inventaire.RetirerEquipement;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

@Path("/heroes/{heroId}")
@Produces(MediaType.APPLICATION_JSON)
public final class RetirerEquipementResource {
    private final RetirerEquipement useCase;
    private final ConsulterInventaire consulter;
    private final AutorisationInventaire autorisation;

    public RetirerEquipementResource(
            RetirerEquipement useCase,
            ConsulterInventaire consulter,
            AutorisationInventaire autorisation
    ) {
        this.useCase = useCase;
        this.consulter = consulter;
        this.autorisation = autorisation;
    }

    @DELETE
    @Path("/weapon")
    public InventaireResponse retirerArme(
            @PathParam("heroId") String id,
            @Context ContainerRequestContext context
    ) {
        verifierAutorisation(id, context);
        useCase.arme(id);
        return InventaireMapper.versReponse(consulter.executer(id));
    }

    @DELETE
    @Path("/armor")
    public InventaireResponse retirerArmure(
            @PathParam("heroId") String id,
            @Context ContainerRequestContext context
    ) {
        verifierAutorisation(id, context);
        useCase.armure(id);
        return InventaireMapper.versReponse(consulter.executer(id));
    }

    private void verifierAutorisation(String heroId, ContainerRequestContext context) {
        Object property = context.getProperty(AuthenticationFilter.AUTHENTICATED_PLAYER_ID);
        PlayerId playerId = property instanceof PlayerId id ? id : null;
        autorisation.verifier(playerId, heroId);
    }
}

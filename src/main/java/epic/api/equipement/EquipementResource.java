package epic.api.equipement;

import epic.api.inventaire.InventaireMapper;
import epic.api.inventaire.InventaireResponse;
import epic.api.security.AuthenticationFilter;
import epic.application.inventaire.AutorisationInventaire;
import epic.application.inventaire.ConsulterInventaire;
import epic.application.inventaire.EquiperArmeOuArmure;
import epic.domain.player.identity.PlayerId;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

@Path("/heroes/{heroId}")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public final class EquipementResource {
    private final EquiperArmeOuArmure useCase;
    private final ConsulterInventaire consulter;
    private final AutorisationInventaire autorisation;

    public EquipementResource(
            EquiperArmeOuArmure useCase,
            ConsulterInventaire consulter,
            AutorisationInventaire autorisation
    ) {
        this.useCase = useCase;
        this.consulter = consulter;
        this.autorisation = autorisation;
    }

    @PUT
    @Path("/weapon")
    public InventaireResponse equiperArme(
            @PathParam("heroId") String id,
            @Valid EquipementRequest request,
            @Context ContainerRequestContext context
    ) {
        verifierAutorisation(id, context);
        useCase.arme(id, request.equipmentId());
        return InventaireMapper.versReponse(consulter.executer(id));
    }

    @PUT
    @Path("/armor")
    public InventaireResponse equiperArmure(
            @PathParam("heroId") String id,
            @Valid EquipementRequest request,
            @Context ContainerRequestContext context
    ) {
        verifierAutorisation(id, context);
        useCase.armure(id, request.equipmentId());
        return InventaireMapper.versReponse(consulter.executer(id));
    }

    private void verifierAutorisation(String heroId, ContainerRequestContext context) {
        Object property = context.getProperty(AuthenticationFilter.AUTHENTICATED_PLAYER_ID);
        PlayerId playerId = property instanceof PlayerId id ? id : null;
        autorisation.verifier(playerId, heroId);
    }
}

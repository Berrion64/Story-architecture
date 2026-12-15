package epic.api.combat;

import combat.domain.ActionCombat;
import combat.domain.ActionType;
import epic.api.security.AuthenticationFilter;
import epic.application.combat.ActionCombatInvalideException;
import epic.application.combat.ConsulterCombat;
import epic.application.combat.ModifierCombat;
import epic.domain.player.identity.PlayerId;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.Objects;

@Path("/games/{gameId}/combat")
@Produces(MediaType.APPLICATION_JSON)
public final class CombatResource {

    private final ConsulterCombat consulter;
    private final ModifierCombat modifier;

    public CombatResource(
            ConsulterCombat consulter,
            ModifierCombat modifier
    ) {
        this.consulter = Objects.requireNonNull(consulter);
        this.modifier = Objects.requireNonNull(modifier);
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

    @POST
    @Path("/actions")
    @Consumes(MediaType.APPLICATION_JSON)
    public ActionCombatResponse executerAction(
            @PathParam("gameId") String partieId,
            ActionCombatRequest requete,
            @Context ContainerRequestContext contexte
    ) {
        ActionCombat action = convertirAction(requete);

        var resultat = modifier.executerAction(
                partieId,
                identifierJoueur(contexte),
                action
        );

        return new ActionCombatResponse(
                resultat.successful(),
                resultat.message(),
                resultat.value(),
                CombatMapper.convertir(resultat.combat())
        );
    }

    @POST
    @Path("/end-turn")
    public CombatResponse terminerTour(
            @PathParam("gameId") String partieId,
            @Context ContainerRequestContext contexte
    ) {
        return CombatMapper.convertir(
                modifier.terminerTour(
                        partieId,
                        identifierJoueur(contexte)
                )
        );
    }

    private ActionCombat convertirAction(
            ActionCombatRequest requete
    ) {
        if (requete == null || requete.type() == null) {
            throw new ActionCombatInvalideException(
                    "Le type d'action est obligatoire."
            );
        }

        try {
            return new ActionCombat(
                    ActionType.valueOf(requete.type()),
                    requete.targetId(),
                    requete.spellName(),
                    requete.targetIds()
            );
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ActionCombatInvalideException(
                    "Action de combat invalide."
            );
        }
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
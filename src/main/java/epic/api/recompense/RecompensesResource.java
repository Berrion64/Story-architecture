package epic.api.recompense;

import epic.api.inventaire.InventaireMapper;
import epic.api.inventaire.ObjetResponse;
import epic.api.security.AuthenticatedPlayer;
import epic.application.partie.AutorisationPartie;
import epic.application.recompense.AttribuerButin;
import epic.application.recompense.ConsulterButin;
import epic.application.recompense.RecupererRecompenses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import java.util.Objects;

@Path("/parties/{partieId}")
@Produces(MediaType.APPLICATION_JSON)
public class RecompensesResource {
    private final RecupererRecompenses recuperer;
    private final ConsulterButin consulterButin;
    private final AttribuerButin attribuerButin;
    private final AutorisationPartie autorisation;

    public RecompensesResource(RecupererRecompenses recuperer, ConsulterButin consulterButin,
                               AttribuerButin attribuerButin, AutorisationPartie autorisation) {
        this.recuperer = Objects.requireNonNull(recuperer);
        this.consulterButin = Objects.requireNonNull(consulterButin);
        this.attribuerButin = Objects.requireNonNull(attribuerButin);
        this.autorisation = Objects.requireNonNull(autorisation);
    }

    private void verifierAutorisation(String partieId, ContainerRequestContext contexte) {
        autorisation.verifier(AuthenticatedPlayer.of(contexte), partieId);
    }

    @POST
    @Path("/rencontres/{rencontreId}/recompenses")
    public RecompensesResponse recuperer(@PathParam("partieId") String partieId,
                                         @PathParam("rencontreId") String rencontreId,
                                         @Context ContainerRequestContext contexte) {
        verifierAutorisation(partieId, contexte);
        return RecompensesMapper.versReponse(recuperer.executer(RecompensesMapper.versCommande(partieId, rencontreId)));
    }

    @GET
    @Path("/butin")
    public List<ButinResponse> butinEnAttente(@PathParam("partieId") String partieId,
                                              @Context ContainerRequestContext contexte) {
        verifierAutorisation(partieId, contexte);
        return consulterButin.executer(partieId).stream().map(RecompensesMapper::versReponse).toList();
    }

    @POST
    @Path("/butin/{butinId}/attribuer")
    @Consumes(MediaType.APPLICATION_JSON)
    public ObjetResponse attribuer(@PathParam("partieId") String partieId, @PathParam("butinId") String butinId,
                                   @NotNull(message = "Le corps de la requête est requis.") @Valid
                                   AttribuerButinRequest requete,
                                   @Context ContainerRequestContext contexte) {
        verifierAutorisation(partieId, contexte);
        return InventaireMapper.versReponse(
                attribuerButin.executer(RecompensesMapper.versCommande(partieId, butinId, requete)));
    }
}

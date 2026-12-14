package epic.api.journal;

import epic.api.security.AuthenticatedPlayer;
import epic.application.journal.ConsulterJournal;
import epic.application.partie.AutorisationPartie;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;

import java.util.Objects;

@Path("/parties/{partieId}/journal")
@Produces(MediaType.APPLICATION_JSON)
public class JournalResource {
    private final ConsulterJournal consulter;
    private final AutorisationPartie autorisation;

    public JournalResource(ConsulterJournal consulter, AutorisationPartie autorisation) {
        this.consulter = Objects.requireNonNull(consulter);
        this.autorisation = Objects.requireNonNull(autorisation);
    }

    @GET
    public PageEvenementsResponse consulter(
            @PathParam("partieId") String partieId,
            @QueryParam("page") @DefaultValue("0") @Min(value = 0, message = "« page » commence à 0.") int page,
            @QueryParam("taille") @DefaultValue("20")
            @Min(value = 1, message = "« taille » vaut au moins 1.")
            @Max(value = 100, message = "« taille » vaut au plus 100.") int taille,
            @Context ContainerRequestContext contexte) {
        autorisation.verifier(AuthenticatedPlayer.of(contexte), partieId);
        return JournalMapper.versReponse(consulter.executer(JournalMapper.versCommande(partieId, page, taille)));
    }
}

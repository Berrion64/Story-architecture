package epic.api.journal;

import epic.application.journal.ConsulterJournal;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/parties/{partieId}/journal")
@Produces(MediaType.APPLICATION_JSON)
public class JournalResource {
    private final ConsulterJournal consulter;

    public JournalResource(ConsulterJournal consulter) {
        this.consulter = consulter;
    }

    @GET
    public PageEvenementsResponse consulter(
            @PathParam("partieId") String partieId,
            @QueryParam("page") @DefaultValue("0") @Min(value = 0, message = "« page » commence à 0.") int page,
            @QueryParam("taille") @DefaultValue("20")
            @Min(value = 1, message = "« taille » vaut au moins 1.")
            @Max(value = 100, message = "« taille » vaut au plus 100.") int taille) {
        return JournalMapper.versReponse(consulter.executer(JournalMapper.versCommande(partieId, page, taille)));
    }
}

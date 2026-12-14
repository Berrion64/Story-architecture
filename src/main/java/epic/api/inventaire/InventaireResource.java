package epic.api.inventaire;

import epic.application.inventaire.ConsulterInventaire;
import epic.application.inventaire.EquiperObjet;
import epic.application.inventaire.JeterObjet;
import epic.application.inventaire.UtiliserPotion;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/heros/{herosId}/inventaire")
@Produces(MediaType.APPLICATION_JSON)
public class InventaireResource {
    private final ConsulterInventaire consulter;
    private final EquiperObjet equiper;
    private final UtiliserPotion utiliserPotion;
    private final JeterObjet jeter;

    public InventaireResource(ConsulterInventaire consulter, EquiperObjet equiper, UtiliserPotion utiliserPotion,
                              JeterObjet jeter) {
        this.consulter = consulter;
        this.equiper = equiper;
        this.utiliserPotion = utiliserPotion;
        this.jeter = jeter;
    }

    @GET
    public InventaireResponse consulter(@PathParam("herosId") String herosId) {
        return InventaireMapper.versReponse(consulter.executer(herosId));
    }

    @POST
    @Path("/{objetId}/equiper")
    public ObjetResponse equiper(@PathParam("herosId") String herosId, @PathParam("objetId") String objetId) {
        return InventaireMapper.versReponse(equiper.executer(InventaireMapper.versCommande(herosId, objetId)));
    }

    @POST
    @Path("/{objetId}/utiliser")
    public PotionResponse utiliserPotion(@PathParam("herosId") String herosId, @PathParam("objetId") String objetId) {
        return InventaireMapper.versReponse(utiliserPotion.executer(InventaireMapper.versCommande(herosId, objetId)));
    }

    @DELETE
    @Path("/{objetId}")
    public Response jeter(@PathParam("herosId") String herosId, @PathParam("objetId") String objetId) {
        jeter.executer(InventaireMapper.versCommande(herosId, objetId));
        return Response.noContent().build();
    }
}

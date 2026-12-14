package epic.api.equipement;
import epic.application.inventaire.EquiperArmeOuArmure;
import epic.application.inventaire.ConsulterInventaire;
import epic.api.inventaire.InventaireMapper;
import epic.api.inventaire.InventaireResponse;
import jakarta.validation.Valid; import jakarta.ws.rs.*; import jakarta.ws.rs.core.MediaType;
@Path("/heroes/{heroId}") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
public final class EquipementResource {
 private final EquiperArmeOuArmure useCase; private final ConsulterInventaire consulter;
 public EquipementResource(EquiperArmeOuArmure useCase,ConsulterInventaire consulter){this.useCase=useCase;this.consulter=consulter;}
 @PUT @Path("/weapon") public InventaireResponse equiperArme(@PathParam("heroId") String id,@Valid EquipementRequest req){useCase.arme(id,req.equipmentId());return InventaireMapper.versReponse(consulter.executer(id));}
 @PUT @Path("/armor") public InventaireResponse equiperArmure(@PathParam("heroId") String id,@Valid EquipementRequest req){useCase.armure(id,req.equipmentId());return InventaireMapper.versReponse(consulter.executer(id));}
}

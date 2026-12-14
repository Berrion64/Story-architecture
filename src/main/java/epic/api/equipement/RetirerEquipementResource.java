package epic.api.equipement;
import epic.application.inventaire.RetirerEquipement; import epic.application.inventaire.ConsulterInventaire;
import epic.api.inventaire.InventaireMapper; import epic.api.inventaire.InventaireResponse;
import jakarta.ws.rs.*; import jakarta.ws.rs.core.*;
@Path("/heroes/{heroId}") @Produces(MediaType.APPLICATION_JSON)
public final class RetirerEquipementResource {
 private final RetirerEquipement useCase; private final ConsulterInventaire consulter;
 public RetirerEquipementResource(RetirerEquipement u,ConsulterInventaire c){useCase=u;consulter=c;}
 @DELETE @Path("/weapon") public InventaireResponse retirerArme(@PathParam("heroId") String id){useCase.arme(id);return InventaireMapper.versReponse(consulter.executer(id));}
 @DELETE @Path("/armor") public InventaireResponse retirerArmure(@PathParam("heroId") String id){useCase.armure(id);return InventaireMapper.versReponse(consulter.executer(id));}
}

package epic.application.inventaire;
import epic.domain.heros.DepotHeros;
import epic.domain.heros.Heros;
import epic.domain.heros.HerosHorsCombatException;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;

/** H8: déséquipe sans retirer l'objet de l'inventaire. */
public final class RetirerEquipement {
 private final DepotHeros heros; private final DepotParties parties; private final Journal journal;
 public RetirerEquipement(DepotHeros heros, DepotParties parties, Journal journal){this.heros=heros;this.parties=parties;this.journal=journal;}
 public void arme(String id){retirer(id,true);} public void armure(String id){retirer(id,false);}
 private void retirer(String id, boolean arme){Heros h=heros.obtenirHeros(id);if(h.estHorsCombat())throw new HerosHorsCombatException(h.getNom(),"retirer son équipement");if(arme)h.retirerArmeEquipee();else h.retirerArmureEquipee();parties.trouverPartieDuHeros(id).ifPresent(p->journal.logEvenement(p.getId(),h.getNom()+" retire son "+(arme?"arme":"armure")));}
}

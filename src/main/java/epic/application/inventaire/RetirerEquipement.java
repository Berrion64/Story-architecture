package epic.application.inventaire;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.heros.HerosHorsCombatException;
import epic.domain.journal.Journal;
import epic.domain.partie.DepotParties;
import epic.domain.hero.identity.HeroId;

/** H8: déséquipe sans retirer l'objet de l'inventaire. */
public final class RetirerEquipement {
 private final HeroRepository heros; private final DepotParties parties; private final Journal journal;
 public RetirerEquipement(HeroRepository heros, DepotParties parties, Journal journal){this.heros=heros;this.parties=parties;this.journal=journal;}
 public void arme(String id){retirer(id,true);} public void armure(String id){retirer(id,false);}
 private void retirer(String id, boolean arme){
  HeroId heroId = HeroId.from(id);
  Hero h = heros.getByIdOrThrow(heroId);
     if(h.isIncapacitated())throw new HerosHorsCombatException(h.getName(),"retirer son équipement");if(arme)h.desequiperArme();else h.desequiperArmure();parties.trouverPartieDuHeros(id).ifPresent(p->journal.logEvenement(p.getId(),h.getName()+" retire son "+(arme?"arme":"armure")));}
}

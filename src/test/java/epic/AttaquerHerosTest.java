package epic;

import epic.application.combat.AttaquerHeros;
import epic.domain.heros.Heros;
import epic.domain.partie.Partie;
import epic.H9.DesFixes;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AttaquerHerosTest {
 @Test void coupCritiqueElimineCibleAccordeXpEtPotion(){
  ScenarioJeu scenario=new ScenarioJeu();
  Heros attaquant=scenario.heros(epic.domain.heros.ClasseHeros.GUERRIER);
  Heros cible=HerosMock.blesser(scenario.heros(epic.domain.heros.ClasseHeros.RODEUR),1);
  Partie partie=scenario.partie("partie-combat",attaquant,cible); partie.demarrerCombat("combat-1");
  AttaquerHeros useCase=new AttaquerHeros(scenario.depots,scenario.depots,new DesFixes(20,4,4),scenario.progression,scenario.catalogue,scenario.journal);
  AttaquerHeros.Resultat resultat=useCase.executer(attaquant.getId(),cible.getId());
  assertEquals("CRITICAL_HIT",resultat.outcome());
  assertTrue(resultat.targetDefeated());
  assertEquals(300,resultat.experienceGained());
  assertNotNull(resultat.itemGained());
  assertEquals(300,attaquant.getXp());
 }
}

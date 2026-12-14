package epic.application.combat;

import epic.domain.des.Des;
import epic.domain.heros.*;
import epic.domain.partie.*;
import epic.domain.progression.*;
import epic.domain.erreur.ErreurJeu;
import epic.domain.erreur.CodeErreur;
import epic.domain.journal.Journal;
import java.util.List;

/** Cas d'utilisation H9. Le générateur de dés est un port injectable (tests déterministes). */
public final class AttaquerHeros {
 public record Resultat(String attackerId,String targetId,int roll,int attackTotal,int targetArmorClass,String outcome,int damage,int targetCurrentHp,int targetMaxHp,boolean targetDefeated,int experienceGained,String itemGained,String gameState) {}
 private static final int BONUS_MAITRISE=2, XP_ELIMINATION=300;
 private final DepotHeros heros; private final DepotParties parties; private final Des des;
 private final ServiceProgression progression; private final CatalogueObjets catalogue; private final Journal journal;
 public AttaquerHeros(DepotHeros h,DepotParties p,Des d,ServiceProgression progression,CatalogueObjets c,Journal j){this.heros=h;this.parties=p;this.des=d;this.progression=progression;this.catalogue=c;this.journal=j;}
 public Resultat executer(String attackerId,String targetId){
  if(attackerId==null||targetId==null||targetId.isBlank()) throw new IllegalArgumentException("targetHeroId est obligatoire");
  if(attackerId.equals(targetId)) throw new ErreurAttaque(CodeErreur.INVALID_TARGET,"Un héros ne peut pas s'attaquer lui-même");
  Heros attacker=heros.obtenirHeros(attackerId);
  Heros target=heros.trouverHeros(targetId).orElseThrow(()->new ErreurAttaque(CodeErreur.TARGET_NOT_FOUND,"Cible introuvable"));
  Partie game=parties.trouverPartieDuHeros(attackerId).orElseThrow(()->new ErreurAttaque(CodeErreur.ACTION_INTERDITE_EN_COMBAT,"L'attaquant n'est dans aucune partie"));
  if(!game.estEnCombat()||game.estTerminee()) throw new ErreurAttaque(CodeErreur.ACTION_INTERDITE_EN_COMBAT,"La partie n'est pas en cours");
  if(!game.contientHeros(targetId)) throw new ErreurAttaque(CodeErreur.TARGET_NOT_IN_SAME_GAME,"La cible n'est pas dans la même partie");
  if(attacker.estHorsCombat()) throw new ErreurAttaque(CodeErreur.HEROS_HORS_COMBAT,"L'attaquant est éliminé");
  if(target.estHorsCombat()) throw new ErreurAttaque(CodeErreur.TARGET_OUT_OF_COMBAT,"La cible est éliminée");
  Arme arme=attacker.armeEquipee().orElse(null);
  Caracteristique caracteristique=arme==null?Caracteristique.FORCE:arme.caracteristique();
  int mod=attacker.getModificateur(caracteristique);
  Des.ResultatDe jetAttaque=des.roll(1,20,mod+BONUS_MAITRISE); int d20=jetAttaque.jets().get(0); int total=jetAttaque.total();
  int ca=target.classeArmureBase(); boolean touche=d20==20||(d20!=1&&total>=ca);
  String issue=d20==20?"CRITICAL_HIT":d20==1?"CRITICAL_MISS":touche?"HIT":"MISS";
  int degats=0;
  if(touche){De de=arme==null?new De(1,4,0):arme.degats();int nb=d20==20?de.nb()*2:de.nb();degats=des.roll(nb,de.faces(),mod).total();target.subirDegats(degats);}
  boolean elimine=target.estHorsCombat(); int xp=0; String item=null;
  if(elimine){xp=XP_ELIMINATION;progression.distribuerXp(List.of(attacker),xp);if(attacker.nombreObjets()<Inventaire.CAPACITE_MAX){Objet potion=catalogue.creer("healing-potion");attacker.ajouterObjet(potion);item=potion.id();}}
  long debout=game.getGroupe().stream().map(heros::obtenirHeros).filter(h->!h.estHorsCombat()).count();
  if(debout<=1) game.terminer();
  journal.logEvenement(game.getId(),attacker.getNom()+" attaque "+target.getNom()+" : "+issue+", "+degats+" dégâts");
  return new Resultat(attackerId,targetId,d20,total,ca,issue,degats,target.getPvActuels(),target.getPvMax(),elimine,xp,item,game.estTerminee()?"FINISHED":"IN_PROGRESS");
 }
}

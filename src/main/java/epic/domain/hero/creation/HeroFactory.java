package epic.domain.hero.creation;

import epic.domain.hero.entity.Hero;
import epic.domain.hero.identity.*;
import epic.domain.player.identity.PlayerId;
import epic.domain.hero.ability.*;
import epic.domain.hero.species.Species;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.resource.*;
public final class HeroFactory {
 public Hero create(PlayerId owner,HeroName name,Species species,HeroClass type,BaseAbilities base) {
  Abilities abilities=species.applyTo(base);
  // TODO(E) : Résoudre les identifiants du matériel initial dans le catalogue et équiper le héros via l’inventaire partagé.
  return new Hero(HeroId.generate(),owner,name,species,type,abilities,HitPoints.full(type.baseHitPoints(),abilities.getModifier(Ability.CONSTITUTION)),MagicPoints.full(type.initialMagic()),new InitialEquipment(type.initialWeaponId(),type.initialArmorId()));
 }
}

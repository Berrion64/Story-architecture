package epic.domain.hero.heroClass;

import epic.domain.hero.ability.Ability;
import java.util.*;
public enum HeroClass {
 WARRIOR(12,0,Ability.STRENGTH,"longsword","chain-mail"), RANGER(10,0,Ability.DEXTERITY,"bow","leather-armor"), MAGE(6,10,Ability.INTELLIGENCE,"staff",null), CLERIC(10,8,Ability.WISDOM,"mace","chain-mail");
 private final int baseHitPoints, initialMagic;
 private final Ability dominantAbility;
 private final String weaponId, armorId;
 HeroClass(int hp,int magic,Ability ability,String weapon,String armor) { baseHitPoints=hp; initialMagic=magic; dominantAbility=ability; weaponId=weapon; armorId=armor; }
 public int baseHitPoints(){return baseHitPoints;}
 public int initialMagic(){return initialMagic;}
 public Ability dominantAbility(){return dominantAbility;}
 public String initialWeaponId(){return weaponId;}
 public Optional<String> initialArmorId(){return Optional.ofNullable(armorId);}
}

package epic.domain.hero.heroClass;

import java.util.Set;
public final class ClassRestrictions {
 private ClassRestrictions() {}
 // TODO(E) : Harmoniser les catégories d’armes et d’armures avec le catalogue partagé.
 public static boolean allowsWeapon(HeroClass type, String category, boolean melee) {
  return switch(type) { case WARRIOR -> melee; case RANGER -> Set.of("BOW","DAGGER","SWORD").contains(category); case MAGE -> Set.of("STAFF","DAGGER").contains(category); case CLERIC -> Set.of("MACE","STAFF").contains(category); };
 }
 public static boolean allowsArmor(HeroClass type,String category) {
  return switch(type) { case WARRIOR,CLERIC -> Set.of("LIGHT","HEAVY").contains(category); case RANGER -> "LIGHT".equals(category); case MAGE -> false; };
 }
}

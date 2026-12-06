package epic.domain.hero.heroClass;

public final class ClassRestrictions {

    private ClassRestrictions() {}

    // TODO(E) : Harmoniser les catégories d’armes et d’armures avec le catalogue partagé.
    public static boolean allowsWeapon(HeroClass type, String category, boolean melee) {
        return type.allowsWeapon(category, melee);
    }

    public static boolean allowsArmor(HeroClass type, String category) {
        return type.allowsArmor(category);
    }
}

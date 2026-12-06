package epic.domain.hero.heroClass;

import epic.domain.hero.ability.Ability;

import java.util.Optional;
import java.util.Set;

public enum HeroClass {
    WARRIOR(12, 0, Ability.STRENGTH, "longsword", "chain-mail", true, Set.of(), Set.of("LIGHT", "HEAVY")),
    RANGER(10, 0, Ability.DEXTERITY, "bow", "leather-armor", false, Set.of("BOW", "DAGGER", "SWORD"), Set.of("LIGHT")),
    MAGE(6, 10, Ability.INTELLIGENCE, "staff", null, false, Set.of("STAFF", "DAGGER"), Set.of()),
    CLERIC(10, 8, Ability.WISDOM, "mace", "chain-mail", false, Set.of("MACE", "STAFF"), Set.of("LIGHT", "HEAVY"));

    private final int baseHitPoints;
    private final int initialMagic;
    private final Ability dominantAbility;
    private final String weaponId;
    private final String armorId;
    private final boolean allowsAllMeleeWeapons;
    private final Set<String> allowedWeaponCategories;
    private final Set<String> allowedArmorCategories;

    HeroClass(
            int baseHitPoints,
            int initialMagic,
            Ability dominantAbility,
            String weaponId,
            String armorId,
            boolean allowsAllMeleeWeapons,
            Set<String> allowedWeaponCategories,
            Set<String> allowedArmorCategories
    ) {
        this.baseHitPoints = baseHitPoints;
        this.initialMagic = initialMagic;
        this.dominantAbility = dominantAbility;
        this.weaponId = weaponId;
        this.armorId = armorId;
        this.allowsAllMeleeWeapons = allowsAllMeleeWeapons;
        this.allowedWeaponCategories = allowedWeaponCategories;
        this.allowedArmorCategories = allowedArmorCategories;
    }

    public int baseHitPoints() {
        return baseHitPoints;
    }

    public int initialMagic() {
        return initialMagic;
    }

    public Ability dominantAbility() {
        return dominantAbility;
    }

    public String initialWeaponId() {
        return weaponId;
    }

    public Optional<String> initialArmorId() {
        return Optional.ofNullable(armorId);
    }

    public boolean allowsWeapon(String category, boolean melee) {
        return (allowsAllMeleeWeapons && melee)
                || (category != null && allowedWeaponCategories.contains(category));
    }

    public boolean allowsArmor(String category) {
        return category != null && allowedArmorCategories.contains(category);
    }
}

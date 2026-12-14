package epic.hero.domain;

import java.util.Arrays;

public enum HeroClass {
    WARRIOR(12, new EquipmentItem("longsword", "Épée longue"), new EquipmentItem("chain-mail", "Armure de mailles")),
    RANGER(10, new EquipmentItem("bow", "Arc"), new EquipmentItem("leather-armor", "Armure de cuir"));

    private static final String OPTION_NAME = "la classe";

    private final int baseHitPoints;
    private final EquipmentItem starterWeapon;
    private final EquipmentItem starterArmor;

    HeroClass(int baseHitPoints, EquipmentItem starterWeapon, EquipmentItem starterArmor) {
        this.baseHitPoints = baseHitPoints;
        this.starterWeapon = starterWeapon;
        this.starterArmor = starterArmor;
    }

    public static HeroClass fromName(String name) {
        return Arrays.stream(values())
                .filter(heroClass -> heroClass.name().equals(name))
                .findFirst()
                .orElseThrow(() -> UnknownOptionException.among(OPTION_NAME, name, values()));
    }

    public int baseHitPoints() {
        return baseHitPoints;
    }

    public EquipmentItem starterWeapon() {
        return starterWeapon;
    }

    public EquipmentItem starterArmor() {
        return starterArmor;
    }
}

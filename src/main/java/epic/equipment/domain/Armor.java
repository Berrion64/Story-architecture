package epic.equipment.domain;

import java.util.Objects;

public record Armor(
        EquipmentId id,
        String name,
        ArmorCategory category,
        int baseArmorClass,
        Ability ability
) implements Equipment {

    public Armor {
        Objects.requireNonNull(id);
        Objects.requireNonNull(category);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Armor name cannot be empty"
            );
        }

        if (baseArmorClass <= 0) {
            throw new IllegalArgumentException(
                    "Armor class must be positive"
            );
        }
    }

    @Override
    public EquipmentType type() {
        return EquipmentType.ARMOR;
    }
}

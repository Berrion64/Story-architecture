package epic.equipment.domain;

import java.util.Objects;

public record Potion(
        EquipmentId id,
        String name,
        String healing
) implements Equipment {

    public Potion {
        Objects.requireNonNull(id);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Potion name cannot be empty"
            );
        }

        if (healing == null || healing.isBlank()) {
            throw new IllegalArgumentException(
                    "Healing cannot be empty"
            );
        }
    }

    @Override
    public EquipmentType type() {
        return EquipmentType.POTION;
    }
}
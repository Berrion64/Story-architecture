package epic.equipment.domain;

import java.util.Objects;

public record Weapon(
        EquipmentId id,
        String name,
        String damageDie,
        Ability ability
) implements Equipment {

    public Weapon {
        Objects.requireNonNull(id);
        Objects.requireNonNull(ability);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Weapon name cannot be empty"
            );
        }

        if (damageDie == null || damageDie.isBlank()) {
            throw new IllegalArgumentException(
                    "Damage die cannot be empty"
            );
        }
    }

    @Override
    public EquipmentType type() {
        return EquipmentType.WEAPON;
    }
}

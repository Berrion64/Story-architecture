package epic.equipment.application;

import epic.equipment.domain.Armor;
import epic.equipment.domain.Equipment;
import epic.equipment.domain.Potion;
import epic.equipment.domain.Weapon;

public class EquipmentOutputMapper {

    public EquipmentOutput toOutput(Equipment equipment) {
        return switch (equipment) {
            case Weapon weapon -> toWeaponOutput(weapon);
            case Armor armor -> toArmorOutput(armor);
            case Potion potion -> toPotionOutput(potion);
            default -> throw new IllegalArgumentException(
                    "Unsupported equipment type"
            );
        };
    }

    private EquipmentOutput toWeaponOutput(Weapon weapon) {
        return new EquipmentOutput(
                weapon.id().value(),
                weapon.name(),
                weapon.type().name(),
                weapon.damageDie(),
                weapon.ability().name(),
                null,
                null,
                null
        );
    }

    private EquipmentOutput toArmorOutput(Armor armor) {
        return new EquipmentOutput(
                armor.id().value(),
                armor.name(),
                armor.type().name(),
                null,
                armor.ability() == null
                        ? null
                        : armor.ability().name(),
                armor.category().name(),
                armor.baseArmorClass(),
                null
        );
    }

    private EquipmentOutput toPotionOutput(Potion potion) {
        return new EquipmentOutput(
                potion.id().value(),
                potion.name(),
                potion.type().name(),
                null,
                null,
                null,
                null,
                potion.healing()
        );
    }
}

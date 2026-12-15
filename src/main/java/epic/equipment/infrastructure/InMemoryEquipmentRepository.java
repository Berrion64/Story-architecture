package epic.equipment.infrastructure;

import epic.equipment.domain.*;
import java.util.Optional;
import java.util.List;

public class InMemoryEquipmentRepository implements EquipmentRepository {

    private final List<Equipment> equipment;

    public InMemoryEquipmentRepository() {
        equipment = List.of(
                new Weapon(
                        new EquipmentId("longsword"),
                        "Épée longue",
                        "1d8",
                        Ability.STRENGTH
                ),
                new Weapon(
                        new EquipmentId("axe"),
                        "Hache",
                        "1d10",
                        Ability.STRENGTH
                ),
                new Weapon(
                        new EquipmentId("mace"),
                        "Masse",
                        "1d6",
                        Ability.STRENGTH
                ),
                new Weapon(
                        new EquipmentId("dagger"),
                        "Dague",
                        "1d4",
                        Ability.DEXTERITY
                ),
                new Weapon(
                        new EquipmentId("bow"),
                        "Arc",
                        "1d8",
                        Ability.DEXTERITY
                ),
                new Weapon(
                        new EquipmentId("staff"),
                        "Bâton",
                        "1d6",
                        Ability.STRENGTH
                ),
                new Armor(
                        new EquipmentId("leather-armor"),
                        "Armure de cuir",
                        ArmorCategory.LIGHT,
                        11,
                        Ability.DEXTERITY
                ),
                new Armor(
                        new EquipmentId("chain-mail"),
                        "Armure de mailles",
                        ArmorCategory.HEAVY,
                        16,
                        null
                ),
                new Potion(
                        new EquipmentId("healing-potion"),
                        "Potion de soin",
                        "2d4 + 2"
                )
        );
    }

    @Override
    public List<Equipment> findAll() {
        return equipment;
    }

    @Override
    public Optional<Equipment> findById(EquipmentId id) {
        return equipment.stream()
                .filter(item -> item.id().equals(id))
                .findFirst();
    }
}



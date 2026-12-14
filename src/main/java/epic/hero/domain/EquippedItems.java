package epic.hero.domain;

import java.util.Objects;
import java.util.Optional;

public record EquippedItems(Optional<EquipmentItem> weapon, Optional<EquipmentItem> armor) {

    public EquippedItems {
        Objects.requireNonNull(weapon);
        Objects.requireNonNull(armor);
    }

    public static EquippedItems wearing(EquipmentItem weapon, EquipmentItem armor) {
        return new EquippedItems(Optional.of(weapon), Optional.of(armor));
    }
}

package epic.hero.domain;

import java.util.List;
import java.util.Objects;

public record Inventory(List<EquipmentItem> items) {

    public Inventory {
        items = List.copyOf(Objects.requireNonNull(items));
    }

    public static Inventory containing(EquipmentItem... items) {
        return new Inventory(List.of(items));
    }
}

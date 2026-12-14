package epic.hero.domain;

import java.util.Objects;

public record EquipmentItem(String id, String name) {

    public EquipmentItem {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
    }
}

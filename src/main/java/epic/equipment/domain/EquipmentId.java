package epic.equipment.domain;

public record EquipmentId(String value) {

    public EquipmentId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Equipment id cannot be empty"
            );
        }
    }
}

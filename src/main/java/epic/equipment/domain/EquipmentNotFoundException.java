package epic.equipment.domain;

public class EquipmentNotFoundException extends RuntimeException {

    public EquipmentNotFoundException(EquipmentId id) {
        super("Equipment not found: " + id.value());
    }
}

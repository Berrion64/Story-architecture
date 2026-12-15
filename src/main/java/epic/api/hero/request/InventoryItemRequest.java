package epic.api.hero.request;

public record InventoryItemRequest(String equipmentId) {

    public boolean hasEquipmentId() {
        return equipmentId != null && !equipmentId.isBlank();
    }
}

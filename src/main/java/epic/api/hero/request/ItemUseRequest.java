package epic.api.hero.request;

public record ItemUseRequest(String equipmentId) {

    public boolean hasEquipmentId() {
        return equipmentId != null && !equipmentId.isBlank();
    }
}

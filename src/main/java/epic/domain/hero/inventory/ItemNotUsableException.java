package epic.domain.hero.inventory;

public final class ItemNotUsableException extends RuntimeException {

    public ItemNotUsableException(String equipmentId) {
        super(equipmentId + " cannot be used like a potion");
    }
}

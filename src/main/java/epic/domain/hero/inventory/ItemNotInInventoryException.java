package epic.domain.hero.inventory;

public final class ItemNotInInventoryException extends RuntimeException {

    public ItemNotInInventoryException(String equipmentId) {
        super("The hero does not own " + equipmentId);
    }
}

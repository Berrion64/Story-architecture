package epic.domain.hero.inventory;

public final class InventoryFullException extends RuntimeException {

    public InventoryFullException(int capacity) {
        super("The inventory already holds " + capacity + " items");
    }
}

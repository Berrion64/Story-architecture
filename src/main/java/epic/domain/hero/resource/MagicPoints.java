package epic.domain.hero.resource;

public record MagicPoints(int current, int max) {

    public MagicPoints {
        if (max < 0 || current < 0 || current > max) {
            throw new IllegalArgumentException("Invalid magic points");
        }
    }

    public static MagicPoints full(int max) {
        return new MagicPoints(max, max);
    }

    public boolean canSpend(int amount) {
        return amount >= 0 && current >= amount;
    }

    public MagicPoints spend(int amount) {
        if (!canSpend(amount)) {
            throw new IllegalArgumentException("Invalid magic cost");
        }

        return new MagicPoints(current - amount, max);
    }

    public MagicPoints restore() {
        return new MagicPoints(max, max);
    }
}
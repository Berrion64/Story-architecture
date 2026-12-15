package epic.domain.hero.resource;

public record HitPoints(int current, int max) {

    public HitPoints {
        if (max < 1 || current < 0 || current > max) {
            throw new IllegalArgumentException("Invalid hit points");
        }
    }

    public static HitPoints full(int base, int constitutionModifier) {
        int max = Math.max(1, base + constitutionModifier);
        return new HitPoints(max, max);
    }

    public HitPoints takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Invalid damage");
        }

        return new HitPoints(Math.max(0, current - amount), max);
    }

    public HitPoints heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Invalid healing");
        }

        return new HitPoints(current + Math.min(amount, max - current), max);
    }

    public HitPoints restore() {
        return new HitPoints(max, max);
    }

    public boolean isDepleted() {
        return current == 0;
    }

    public HitPoints increaseBy(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Hit points increase cannot be negative");
        }
        return new HitPoints(current + amount, max + amount);
    }
}

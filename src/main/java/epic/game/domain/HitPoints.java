package epic.game.domain;

public record HitPoints(int current, int max) {

    public HitPoints {
        if (max <= 0) {
            throw new IllegalArgumentException(
                    "Maximum hit points must be positive"
            );
        }

        if (current < 0 || current > max) {
            throw new IllegalArgumentException(
                    "Invalid current hit points"
            );
        }
    }

    public static HitPoints full(int max) {
        return new HitPoints(max, max);
    }

    public boolean isEliminated() {
        return current == 0;
    }

    public HitPoints takeDamage(int damage) {
        if (damage < 0) {
            throw new IllegalArgumentException(
                    "Damage cannot be negative"
            );
        }

        return new HitPoints(
                Math.max(0, current - damage),
                max
        );
    }

    public HitPoints restore() {
        return full(max);
    }
}

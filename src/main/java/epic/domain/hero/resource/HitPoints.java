package epic.domain.hero.resource;

// TODO(C, E) : Harmoniser ce type avec les points de vie évolutifs utilisés pour les dégâts, les soins et le repos.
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

    public HitPoints increaseBy(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Hit points increase cannot be negative");
        }
        return new HitPoints(current + amount, max + amount);
    }
}

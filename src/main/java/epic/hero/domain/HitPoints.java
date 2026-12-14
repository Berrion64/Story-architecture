package epic.hero.domain;

public record HitPoints(int current, int max) {
    public static final int MINIMUM_MAX = 1;

    public HitPoints {
        if (max < MINIMUM_MAX || current < 0 || current > max) {
            throw new InvalidHitPointsException(current, max, MINIMUM_MAX);
        }
    }

    public static HitPoints atFirstLevel(int baseHitPoints, int constitutionModifier) {
        int max = Math.max(MINIMUM_MAX, baseHitPoints + constitutionModifier);
        return new HitPoints(max, max);
    }
}

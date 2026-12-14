package epic.hero.domain.fixtures;

import epic.hero.domain.HitPoints;

public final class HitPointsFixture {
    public static final int MINIMUM_MAX = 1;
    public static final int MAX = 15;
    public static final int WOUNDED_CURRENT = 6;

    private HitPointsFixture() {}

    public static HitPoints aHitPoints() {
        return new HitPoints(MAX, MAX);
    }

    public static HitPoints woundedHitPoints() {
        return new HitPoints(WOUNDED_CURRENT, MAX);
    }
}

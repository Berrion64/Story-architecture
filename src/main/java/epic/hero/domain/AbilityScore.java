package epic.hero.domain;

public record AbilityScore(int value) {
    public static final int MINIMUM = 1;
    public static final int MAXIMUM = 20;
    private static final int MODIFIER_REFERENCE = 10;
    private static final int MODIFIER_STEP = 2;

    public AbilityScore {
        if (value < MINIMUM || value > MAXIMUM) {
            throw InvalidAbilityScoreException.outsideRange(value);
        }
    }

    public int modifier() {
        return Math.floorDiv(value - MODIFIER_REFERENCE, MODIFIER_STEP);
    }

    public AbilityScore increasedBy(int bonus) {
        return new AbilityScore(Math.min(MAXIMUM, value + bonus));
    }
}

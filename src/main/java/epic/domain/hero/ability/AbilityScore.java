package epic.domain.hero.ability;

public record AbilityScore(int value) {

    public AbilityScore {
        if (value < 2 || value > 20) {
            throw new IllegalArgumentException("Final score must be 2 to 20");
        }
    }

    public int modifier() {
        return Math.floorDiv(value - 10, 2);
    }
}

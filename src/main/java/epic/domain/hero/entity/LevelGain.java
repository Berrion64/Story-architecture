package epic.domain.hero.entity;

public record LevelGain(int level, int maxHitPointsGained) {

    public LevelGain {
        if (level < 2) {
            throw new IllegalArgumentException("A level gain starts at level 2");
        }

        if (maxHitPointsGained < 1) {
            throw new IllegalArgumentException("A level gives at least 1 hit point");
        }
    }
}

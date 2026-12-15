package epic.domain.hero.progression;

public record ExperienceProgression(int level, int experience) {

    public static final int ELIMINATION_EXPERIENCE = 300;
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 5;

    private static final int[] LEVEL_THRESHOLDS = {0, 300, 900, 2700, 6500};

    public ExperienceProgression {
        if (experience < 0) {
            throw new IllegalArgumentException("Experience cannot be negative");
        }
        if (level < MIN_LEVEL || level > MAX_LEVEL) {
            throw new IllegalArgumentException("Level must be between 1 and 5");
        }
        int expectedMinExperience = LEVEL_THRESHOLDS[level - 1];
        if (experience < expectedMinExperience) {
            throw new IllegalArgumentException("Experience is below threshold for level " + level);
        }
    }

    public static ExperienceProgression initial() {
        return new ExperienceProgression(MIN_LEVEL, 0);
    }

    public static int thresholdForLevel(int targetLevel) {
        if (targetLevel < MIN_LEVEL || targetLevel > MAX_LEVEL) {
            throw new IllegalArgumentException("Invalid level");
        }
        return LEVEL_THRESHOLDS[targetLevel - 1];
    }

    public static int levelForExperience(int totalExperience) {
        if (totalExperience < 0) {
            throw new IllegalArgumentException("Experience cannot be negative");
        }
        for (int candidate = MAX_LEVEL; candidate >= MIN_LEVEL; candidate--) {
            if (totalExperience >= LEVEL_THRESHOLDS[candidate - 1]) {
                return candidate;
            }
        }
        return MIN_LEVEL;
    }

    public GainResult addExperience(int gained) {
        if (gained < 0) {
            throw new IllegalArgumentException("Experience gain cannot be negative");
        }
        int updatedExperience = Math.addExact(experience, gained);
        int updatedLevel = levelForExperience(updatedExperience);
        int levelsGained = updatedLevel - level;
        return new GainResult(new ExperienceProgression(updatedLevel, updatedExperience), gained, levelsGained);
    }

    public record GainResult(ExperienceProgression updated, int experienceGained, int levelsGained) {}
}

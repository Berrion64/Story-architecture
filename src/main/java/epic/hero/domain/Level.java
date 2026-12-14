package epic.hero.domain;

public record Level(int value) {
    public static final int FIRST = 1;

    public Level {
        if (value < FIRST) {
            throw new InvalidLevelException(value, FIRST);
        }
    }

    public static Level first() {
        return new Level(FIRST);
    }
}

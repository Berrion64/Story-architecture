package epic.hero.domain;

public record Experience(int value) {
    public static final int NONE = 0;

    public Experience {
        if (value < NONE) {
            throw new InvalidExperienceException(value);
        }
    }

    public static Experience none() {
        return new Experience(NONE);
    }
}

package epic.hero.domain.fixtures;

import epic.hero.domain.HeroName;

public final class HeroNameFixture {
    public static final int MINIMUM_LENGTH = 2;
    public static final int MAXIMUM_LENGTH = 30;
    public static final String HERO_NAME = "Thorin";
    public static final String OTHER_HERO_NAME = "Lyra";
    public static final String THIRD_HERO_NAME = "Eldrin";
    public static final String BLANK_NAME = "   ";

    private HeroNameFixture() {}

    public static HeroName aHeroName() {
        return new HeroName(HERO_NAME);
    }

    public static HeroName anotherHeroName() {
        return new HeroName(OTHER_HERO_NAME);
    }

    public static HeroName aThirdHeroName() {
        return new HeroName(THIRD_HERO_NAME);
    }

    public static String nameOfLength(int length) {
        return "a".repeat(length);
    }
}

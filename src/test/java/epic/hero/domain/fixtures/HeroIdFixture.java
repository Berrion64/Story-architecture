package epic.hero.domain.fixtures;

import epic.hero.domain.HeroId;

public final class HeroIdFixture {
    public static final String HERO_ID = "h-3";
    public static final String OTHER_HERO_ID = "h-4";
    public static final String THIRD_HERO_ID = "h-8";
    public static final String UNKNOWN_HERO_ID = "h-404";

    private HeroIdFixture() {}

    public static HeroId aHeroId() {
        return new HeroId(HERO_ID);
    }

    public static HeroId anotherHeroId() {
        return new HeroId(OTHER_HERO_ID);
    }

    public static HeroId aThirdHeroId() {
        return new HeroId(THIRD_HERO_ID);
    }

    public static HeroId anUnknownHeroId() {
        return new HeroId(UNKNOWN_HERO_ID);
    }
}

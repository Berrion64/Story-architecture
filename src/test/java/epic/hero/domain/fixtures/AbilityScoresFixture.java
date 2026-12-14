package epic.hero.domain.fixtures;

import epic.hero.domain.AbilityScore;
import epic.hero.domain.AbilityScores;

public final class AbilityScoresFixture {
    public static final int STRENGTH = 16;
    public static final int DEXTERITY = 12;
    public static final int CONSTITUTION = 16;
    public static final int INTELLIGENCE = 8;
    public static final int WISDOM = 10;
    public static final int CHARISMA = 10;

    private AbilityScoresFixture() {}

    public static AbilityScores anAbilityScores() {
        return AbilityScores.of(
                new AbilityScore(STRENGTH),
                new AbilityScore(DEXTERITY),
                new AbilityScore(CONSTITUTION),
                new AbilityScore(INTELLIGENCE),
                new AbilityScore(WISDOM),
                new AbilityScore(CHARISMA));
    }
}

package epic.hero.domain.fixtures;

import epic.hero.domain.ChosenAbilities;

public final class ChosenAbilitiesFixture {
    public static final int CHOSEN_MINIMUM = 3;
    public static final int CHOSEN_MAXIMUM = 18;
    public static final int STRENGTH = 15;
    public static final int DEXTERITY = 12;
    public static final int CONSTITUTION = 14;
    public static final int INTELLIGENCE = 8;
    public static final int WISDOM = 10;
    public static final int CHARISMA = 10;
    public static final int AVERAGE = 10;

    private ChosenAbilitiesFixture() {}

    public static ChosenAbilities aChosenAbilities() {
        return new ChosenAbilities(STRENGTH, DEXTERITY, CONSTITUTION, INTELLIGENCE, WISDOM, CHARISMA);
    }

    public static ChosenAbilities averageChosenAbilities() {
        return new ChosenAbilities(AVERAGE, AVERAGE, AVERAGE, AVERAGE, AVERAGE, AVERAGE);
    }
}

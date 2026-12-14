package epic.hero.domain.fixtures;

import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHARISMA;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CONSTITUTION;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.DEXTERITY;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.INTELLIGENCE;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.STRENGTH;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.WISDOM;

import epic.hero.domain.Ability;
import epic.hero.domain.ChosenAbilities;
import java.util.EnumMap;
import java.util.Map;

public class ChosenAbilitiesBuilder {
    private final Map<Ability, Integer> scores = new EnumMap<>(Ability.class);

    private ChosenAbilitiesBuilder() {
        scores.put(Ability.STRENGTH, STRENGTH);
        scores.put(Ability.DEXTERITY, DEXTERITY);
        scores.put(Ability.CONSTITUTION, CONSTITUTION);
        scores.put(Ability.INTELLIGENCE, INTELLIGENCE);
        scores.put(Ability.WISDOM, WISDOM);
        scores.put(Ability.CHARISMA, CHARISMA);
    }

    public static ChosenAbilitiesBuilder aChosenAbilities() {
        return new ChosenAbilitiesBuilder();
    }

    public ChosenAbilitiesBuilder with(Ability ability, int score) {
        scores.put(ability, score);
        return this;
    }

    public ChosenAbilities build() {
        return new ChosenAbilities(
                scores.get(Ability.STRENGTH),
                scores.get(Ability.DEXTERITY),
                scores.get(Ability.CONSTITUTION),
                scores.get(Ability.INTELLIGENCE),
                scores.get(Ability.WISDOM),
                scores.get(Ability.CHARISMA));
    }
}

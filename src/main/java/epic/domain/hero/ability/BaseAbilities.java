package epic.domain.hero.ability;

import java.util.Map;
import java.util.Objects;

public record BaseAbilities(Map<Ability, Integer> scores) {

    public BaseAbilities {
        scores = Map.copyOf(Objects.requireNonNull(scores, "Ability scores are required"));
        if (scores.size() != Ability.values().length) {
            throw new IllegalArgumentException("Six abilities required");
        }
        for (int score : scores.values()) {
            if (score < 3 || score > 18) {
                throw new IllegalArgumentException("Base score must be 3 to 18");
            }
        }
    }

    public BaseAbilities(
            int strength,
            int dexterity,
            int constitution,
            int intelligence,
            int wisdom,
            int charisma
    ) {
        this(Map.of(
                Ability.STRENGTH, strength,
                Ability.DEXTERITY, dexterity,
                Ability.CONSTITUTION, constitution,
                Ability.INTELLIGENCE, intelligence,
                Ability.WISDOM, wisdom,
                Ability.CHARISMA, charisma
        ));
    }

    public int score(Ability ability) {
        return Objects.requireNonNull(scores.get(ability), "Unknown ability: " + ability);
    }
}

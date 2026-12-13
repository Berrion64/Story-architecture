package epic.domain.hero.ability;

import java.util.Map;
import java.util.Objects;

public final class Abilities {

    private final Map<Ability, AbilityScore> scores;

    public Abilities(Map<Ability, AbilityScore> scores) {
        this.scores = Map.copyOf(scores);
        if (this.scores.size() != Ability.values().length) {
            throw new IllegalArgumentException("Six abilities required");
        }
    }

    public AbilityScore score(Ability ability) {
        return Objects.requireNonNull(scores.get(ability));
    }

    public int getModifier(Ability ability) {
        return score(ability).modifier();
    }

    public Map<Ability, AbilityScore> asMap() {
        return scores;
    }
}

package epic.hero.domain;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class AbilityScores {
    public static final int CHOSEN_MINIMUM = 3;
    public static final int CHOSEN_MAXIMUM = 18;

    private final Map<Ability, AbilityScore> scores;

    private AbilityScores(Map<Ability, AbilityScore> scores) {
        this.scores = Collections.unmodifiableMap(new EnumMap<>(scores));
    }

    public static AbilityScores of(AbilityScore strength, AbilityScore dexterity, AbilityScore constitution,
                                   AbilityScore intelligence, AbilityScore wisdom, AbilityScore charisma) {
        Map<Ability, AbilityScore> all = new EnumMap<>(Ability.class);
        all.put(Ability.STRENGTH, Objects.requireNonNull(strength));
        all.put(Ability.DEXTERITY, Objects.requireNonNull(dexterity));
        all.put(Ability.CONSTITUTION, Objects.requireNonNull(constitution));
        all.put(Ability.INTELLIGENCE, Objects.requireNonNull(intelligence));
        all.put(Ability.WISDOM, Objects.requireNonNull(wisdom));
        all.put(Ability.CHARISMA, Objects.requireNonNull(charisma));
        return new AbilityScores(all);
    }

    public static AbilityScores chosen(ChosenAbilities chosen) {
        return of(
                chosenScore(Ability.STRENGTH, chosen.strength()),
                chosenScore(Ability.DEXTERITY, chosen.dexterity()),
                chosenScore(Ability.CONSTITUTION, chosen.constitution()),
                chosenScore(Ability.INTELLIGENCE, chosen.intelligence()),
                chosenScore(Ability.WISDOM, chosen.wisdom()),
                chosenScore(Ability.CHARISMA, chosen.charisma()));
    }

    public AbilityScore scoreOf(Ability ability) {
        return scores.get(ability);
    }

    public int modifierOf(Ability ability) {
        return scoreOf(ability).modifier();
    }

    public AbilityScores increasedBy(Ability ability, int bonus) {
        Map<Ability, AbilityScore> increased = new EnumMap<>(scores);
        increased.put(ability, scoreOf(ability).increasedBy(bonus));
        return new AbilityScores(increased);
    }

    private static AbilityScore chosenScore(Ability ability, int value) {
        if (value < CHOSEN_MINIMUM || value > CHOSEN_MAXIMUM) {
            throw InvalidAbilityScoreException.outsideChosenRange(ability, value, CHOSEN_MINIMUM, CHOSEN_MAXIMUM);
        }
        return new AbilityScore(value);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof AbilityScores abilityScores && scores.equals(abilityScores.scores);
    }

    @Override
    public int hashCode() {
        return scores.hashCode();
    }
}

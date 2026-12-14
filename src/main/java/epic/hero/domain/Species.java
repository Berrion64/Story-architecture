package epic.hero.domain;

import java.util.Arrays;
import java.util.List;

public enum Species {
    HUMAN(bonus(Ability.STRENGTH, 1), bonus(Ability.DEXTERITY, 1), bonus(Ability.CONSTITUTION, 1),
            bonus(Ability.INTELLIGENCE, 1), bonus(Ability.WISDOM, 1), bonus(Ability.CHARISMA, 1)),
    ELF(bonus(Ability.DEXTERITY, 2), bonus(Ability.INTELLIGENCE, 1)),
    DWARF(bonus(Ability.CONSTITUTION, 2), bonus(Ability.STRENGTH, 1)),
    ORC(bonus(Ability.STRENGTH, 2), bonus(Ability.CONSTITUTION, 1), bonus(Ability.INTELLIGENCE, -1));

    private static final String OPTION_NAME = "l'espèce";

    private final List<AbilityBonus> bonuses;

    Species(AbilityBonus... bonuses) {
        this.bonuses = List.of(bonuses);
    }

    public static Species fromName(String name) {
        return Arrays.stream(values())
                .filter(species -> species.name().equals(name))
                .findFirst()
                .orElseThrow(() -> UnknownOptionException.among(OPTION_NAME, name, values()));
    }

    public AbilityScores applyBonusesTo(AbilityScores scores) {
        AbilityScores adjusted = scores;
        for (AbilityBonus bonus : bonuses) {
            adjusted = adjusted.increasedBy(bonus.ability(), bonus.amount());
        }
        return adjusted;
    }

    private static AbilityBonus bonus(Ability ability, int amount) {
        return new AbilityBonus(ability, amount);
    }

    private record AbilityBonus(Ability ability, int amount) {}
}

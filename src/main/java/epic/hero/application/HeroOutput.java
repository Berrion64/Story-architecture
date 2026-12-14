package epic.hero.application;

import java.util.List;

public record HeroOutput(String id, String playerId, String name, String species, String heroClass, int level,
                         int experience, Abilities abilities, HitPoints hitPoints, Equipment weapon,
                         Equipment armor, List<Equipment> inventory) {

    public record Abilities(Ability strength, Ability dexterity, Ability constitution, Ability intelligence,
                            Ability wisdom, Ability charisma) {}

    public record Ability(int score, int modifier) {}

    public record HitPoints(int current, int max) {}

    public record Equipment(String id, String name) {}
}

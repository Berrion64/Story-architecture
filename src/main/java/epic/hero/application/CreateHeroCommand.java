package epic.hero.application;

import epic.hero.domain.PlayerId;

public record CreateHeroCommand(PlayerId owner, String name, String species, String heroClass,
                                Abilities abilities) {

    public record Abilities(int strength, int dexterity, int constitution, int intelligence, int wisdom,
                            int charisma) {}
}

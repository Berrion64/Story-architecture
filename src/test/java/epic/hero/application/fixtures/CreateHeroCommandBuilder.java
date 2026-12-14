package epic.hero.application.fixtures;

import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHARISMA;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CHOSEN_MAXIMUM;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.CONSTITUTION;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.DEXTERITY;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.INTELLIGENCE;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.STRENGTH;
import static epic.hero.domain.fixtures.ChosenAbilitiesFixture.WISDOM;
import static epic.hero.domain.fixtures.HeroClassFixture.HERO_CLASS;
import static epic.hero.domain.fixtures.HeroClassFixture.UNKNOWN_HERO_CLASS;
import static epic.hero.domain.fixtures.HeroNameFixture.BLANK_NAME;
import static epic.hero.domain.fixtures.HeroNameFixture.HERO_NAME;
import static epic.hero.domain.fixtures.PlayerIdFixture.aPlayerId;
import static epic.hero.domain.fixtures.SpeciesFixture.SPECIES;
import static epic.hero.domain.fixtures.SpeciesFixture.UNKNOWN_SPECIES;

import epic.hero.application.CreateHeroCommand;
import epic.hero.domain.PlayerId;

public class CreateHeroCommandBuilder {
    private PlayerId owner = aPlayerId();
    private String name = HERO_NAME;
    private String species = SPECIES;
    private String heroClass = HERO_CLASS;
    private int strength = STRENGTH;

    public static CreateHeroCommandBuilder aCreateHeroCommand() {
        return new CreateHeroCommandBuilder();
    }

    public CreateHeroCommandBuilder ownedBy(PlayerId owner) {
        this.owner = owner;
        return this;
    }

    public CreateHeroCommandBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CreateHeroCommandBuilder withBlankName() {
        this.name = BLANK_NAME;
        return this;
    }

    public CreateHeroCommandBuilder ofSpecies(String species) {
        this.species = species;
        return this;
    }

    public CreateHeroCommandBuilder withUnknownSpecies() {
        this.species = UNKNOWN_SPECIES;
        return this;
    }

    public CreateHeroCommandBuilder ofClass(String heroClass) {
        this.heroClass = heroClass;
        return this;
    }

    public CreateHeroCommandBuilder withUnknownClass() {
        this.heroClass = UNKNOWN_HERO_CLASS;
        return this;
    }

    public CreateHeroCommandBuilder withInvalidStrength() {
        this.strength = CHOSEN_MAXIMUM + 1;
        return this;
    }

    public CreateHeroCommand build() {
        return new CreateHeroCommand(
                owner,
                name,
                species,
                heroClass,
                new CreateHeroCommand.Abilities(strength, DEXTERITY, CONSTITUTION, INTELLIGENCE, WISDOM, CHARISMA));
    }
}

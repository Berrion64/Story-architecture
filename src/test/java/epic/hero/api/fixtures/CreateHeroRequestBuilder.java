package epic.hero.api.fixtures;

import epic.hero.api.CreateHeroRequest;
import epic.hero.api.CreateHeroRequest.Abilities;

public class CreateHeroRequestBuilder {
    public static final int CHOSEN_MINIMUM = 3;
    public static final int CHOSEN_MAXIMUM = 18;

    private String name = "Borin";
    private String species = "DWARF";
    private String heroClass = "WARRIOR";
    private Integer strength = 15;
    private Integer dexterity = 12;
    private Integer constitution = 14;
    private Integer intelligence = 8;
    private Integer wisdom = 10;
    private Integer charisma = 10;
    private boolean withoutAbilities = false;

    public static CreateHeroRequestBuilder aHeroRequest() {
        return new CreateHeroRequestBuilder();
    }

    public CreateHeroRequestBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public CreateHeroRequestBuilder ofSpecies(String species) {
        this.species = species;
        return this;
    }

    public CreateHeroRequestBuilder ofClass(String heroClass) {
        this.heroClass = heroClass;
        return this;
    }

    public CreateHeroRequestBuilder withStrength(Integer strength) {
        this.strength = strength;
        return this;
    }

    public CreateHeroRequestBuilder withIntelligence(Integer intelligence) {
        this.intelligence = intelligence;
        return this;
    }

    public CreateHeroRequestBuilder withoutAbilities() {
        this.withoutAbilities = true;
        return this;
    }

    public CreateHeroRequest build() {
        Abilities abilities = withoutAbilities
                ? null
                : new Abilities(strength, dexterity, constitution, intelligence, wisdom, charisma);
        return new CreateHeroRequest(name, species, heroClass, abilities);
    }
}

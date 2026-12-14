package epic.hero.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record CreateHeroRequest(
        @NotNull String name,
        @NotNull String species,
        @NotNull String heroClass,
        @NotNull @Valid Abilities abilities) {

    public record Abilities(
            @NotNull Integer strength,
            @NotNull Integer dexterity,
            @NotNull Integer constitution,
            @NotNull Integer intelligence,
            @NotNull Integer wisdom,
            @NotNull Integer charisma) {}
}
